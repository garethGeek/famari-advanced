import { DatePipe } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { DEVICE_STATUSES, DEVICE_TYPES, TrackingDevice, TrackingDeviceRequest, TrackingDeviceStatus } from '../models/tracking.models';
import { TimeAgoPipe } from '../pipes/time-ago.pipe';
import { TrackingDeviceService } from '../services/tracking-device.service';
import { blankToNull, deviceTypeLabel, osmLink } from '../utils/tracking-utils';
import { DeviceSetupGuideComponent } from './device-setup-guide.component';

/** PHP refreshed the device table every 2 minutes. */
const REFRESH_MS = 120_000;

/** Configuration must be empty or a JSON object. */
function jsonObject(control: AbstractControl<string>): ValidationErrors | null {
  const value = (control.value ?? '').trim();
  if (!value) {
    return null;
  }
  try {
    const parsed: unknown = JSON.parse(value);
    return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? null : { json: true };
  } catch {
    return { json: true };
  }
}

/** GPS tracking devices (PHP tracking/devices index, create and edit views). */
@Component({
  selector: 'app-device-list',
  imports: [
    DatePipe,
    RouterLink,
    ReactiveFormsModule,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    ModalComponent,
    FieldErrorComponent,
    StatusBadgeComponent,
    TimeAgoPipe,
    DeviceSetupGuideComponent,
  ],
  templateUrl: './device-list.component.html',
})
export class DeviceListComponent implements OnInit, OnDestroy {
  private readonly devices = inject(TrackingDeviceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly list = new PagedList<TrackingDevice>((q) => this.devices.list(q), { size: 15 });
  protected readonly unassigned = signal<Lookup[]>([]);
  protected readonly deviceTypes = DEVICE_TYPES;
  protected readonly statuses = DEVICE_STATUSES;
  protected readonly deviceTypeLabel = deviceTypeLabel;
  protected readonly osmLink = osmLink;

  protected readonly formOpen = signal(false);
  protected readonly editing = signal<TrackingDevice | null>(null);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    deviceId: ['', [Validators.required, Validators.maxLength(255)]],
    deviceType: ['', Validators.required],
    deviceModel: ['', Validators.maxLength(255)],
    vehicleId: this.fb.control<number | null>(null),
    simCardNumber: ['', Validators.maxLength(255)],
    phoneNumber: ['', Validators.maxLength(255)],
    status: this.fb.control<TrackingDeviceStatus>('ACTIVE'),
    configuration: ['', jsonObject],
    notes: ['', Validators.maxLength(5000)],
  });

  /** Vehicles offered in the form: those without a device, plus the one of the device being edited. */
  protected readonly vehicleOptions = computed<Lookup[]>(() => {
    const options = [...this.unassigned()];
    const current = this.editing();
    if (current?.vehicleId && !options.some((o) => o.id === current.vehicleId)) {
      options.unshift({ id: current.vehicleId, name: current.vehicleName ?? '', code: current.vehicleRegistrationNumber });
    }
    return options;
  });

  /** Model hint by device type (PHP create view script). */
  protected readonly modelHint = signal('e.g., FMB920, ST-906');
  /** IMEI check of the PHP create view: 15 digits (a warning only). */
  protected readonly imeiWarning = signal(false);

  private timer?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    this.list.load();
    this.loadUnassigned();
    this.timer = setInterval(() => this.list.load(), REFRESH_MS);
    this.form.controls.deviceType.valueChanges.subscribe((t) => this.modelHint.set(this.hintFor(t)));
    this.form.controls.deviceId.valueChanges.subscribe((v) => {
      const digits = (v ?? '').trim();
      this.imeiWarning.set(digits.length > 0 && !/^\d{15}$/.test(digits));
    });
    this.handleQueryParams();
  }

  ngOnDestroy(): void {
    clearInterval(this.timer);
  }

  protected openCreate(vehicleId: number | null = null): void {
    this.editing.set(null);
    this.form.reset({
      deviceId: '',
      deviceType: '',
      deviceModel: '',
      vehicleId,
      simCardNumber: '',
      phoneNumber: '',
      status: 'ACTIVE',
      configuration: '',
      notes: '',
    });
    this.serverErrors.set({});
    this.formOpen.set(true);
  }

  protected openEdit(device: TrackingDevice): void {
    this.editing.set(device);
    this.form.reset({
      deviceId: device.deviceId,
      deviceType: device.deviceType,
      deviceModel: device.deviceModel ?? '',
      vehicleId: device.vehicleId,
      simCardNumber: device.simCardNumber ?? '',
      phoneNumber: device.phoneNumber ?? '',
      status: device.status,
      configuration: device.configuration ? this.pretty(device.configuration) : '',
      notes: device.notes ?? '',
    });
    this.serverErrors.set({});
    this.formOpen.set(true);
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: TrackingDeviceRequest = {
      deviceId: v.deviceId.trim(),
      deviceType: v.deviceType,
      deviceModel: blankToNull(v.deviceModel),
      vehicleId: v.vehicleId ? Number(v.vehicleId) : null,
      simCardNumber: blankToNull(v.simCardNumber),
      phoneNumber: blankToNull(v.phoneNumber),
      status: v.status,
      configuration: blankToNull(v.configuration),
      notes: blankToNull(v.notes),
    };
    const editing = this.editing();
    this.saving.set(true);
    this.serverErrors.set({});
    (editing ? this.devices.update(editing.id, body) : this.devices.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.formOpen.set(false);
        this.notify.success(r.description);
        this.list.load();
        this.loadUnassigned();
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(device: TrackingDevice): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete tracking device',
      message: `Delete device ${device.deviceId}? Its GPS history and the fuel sensors linked to it are deleted too. Trips are kept. This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.devices.delete(device.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadUnassigned();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadUnassigned(): void {
    this.devices.unassignedVehicles().subscribe({
      next: (v) => this.unassigned.set(v),
      error: (err) => this.notify.httpError(err),
    });
  }

  /** ?add=1 opens the form, ?vehicle=ID preselects a vehicle, ?edit=ID edits a device (links from the dashboard). */
  private handleQueryParams(): void {
    const params = this.route.snapshot.queryParamMap;
    const vehicle = Number(params.get('vehicle'));
    const edit = Number(params.get('edit'));
    if (edit > 0) {
      this.devices.get(edit).subscribe({
        next: (d) => this.openEdit(d),
        error: (err) => this.notify.httpError(err),
      });
    } else if (vehicle > 0 || params.has('add')) {
      this.openCreate(vehicle > 0 ? vehicle : null);
    }
    if (params.keys.length) {
      this.router.navigate([], { relativeTo: this.route, queryParams: {}, replaceUrl: true });
    }
  }

  private hintFor(type: string): string {
    if (type === 'teltonika') {
      return 'e.g., FMB920, FMB910, FMB640, FMB630';
    }
    if (type === 'sino_track') {
      return 'e.g., ST-906, ST-901, ST-902';
    }
    return 'Device model';
  }

  private pretty(json: string): string {
    try {
      return JSON.stringify(JSON.parse(json), null, 2);
    } catch {
      return json;
    }
  }
}
