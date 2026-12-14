import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { ConnectionTestResult, DeviceRealTimeStatus, UserSyncResult, ZktecoDevice, ZktecoDeviceRequest } from '../models/hr.models';
import { ZktecoDeviceService } from '../services/zkteco-device.service';
import { blankToNull, numberOrNull, timeAgo } from '../utils/hr-format';
import { DeviceSyncModalComponent } from './device-sync-modal.component';

/** IPv4 or IPv6 literal (the API checks it again). */
const IP_PATTERN = /^((25[0-5]|2[0-4]\d|1?\d?\d)\.){3}(25[0-5]|2[0-4]\d|1?\d?\d)$|^[0-9a-fA-F:.]*:[0-9a-fA-F:.]*$/;

/**
 * PHP views hr/zkteco/create, hr/zkteco/edit, settings/zkteco/create and settings/zkteco/edit
 * (edit adds the Device Actions / Danger Zone / Device Information panel).
 * Routes: /hr/zkteco/new, /hr/zkteco/:id/edit
 */
@Component({
  selector: 'app-device-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent, DeviceSyncModalComponent],
  templateUrl: './device-form.component.html',
})
export class DeviceFormComponent implements OnInit {
  private readonly devices = inject(ZktecoDeviceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly device = signal<ZktecoDevice | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly isEdit = computed(() => !!this.id());
  protected readonly testing = signal(false);
  protected readonly testResult = signal<ConnectionTestResult | null>(null);
  protected readonly status = signal<DeviceRealTimeStatus | null>(null);
  protected readonly statusLoading = signal(false);
  protected readonly working = signal(false);
  protected readonly syncDevice = signal<ZktecoDevice | null>(null);
  protected readonly timeAgo = timeAgo;

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(255)]],
    deviceId: ['', Validators.maxLength(255)],
    ipAddress: ['', [Validators.required, Validators.pattern(IP_PATTERN)]],
    port: this.fb.control<number | null>(4370, [Validators.min(1), Validators.max(65535)]),
    serialNumber: ['', [Validators.required, Validators.maxLength(255)]],
    location: ['', Validators.maxLength(255)],
    model: ['', Validators.maxLength(255)],
    isActive: [true],
    notes: ['', Validators.maxLength(5000)],
  });

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      return;
    }
    this.form.controls.deviceId.addValidators(Validators.required);
    this.loading.set(true);
    this.devices.get(id).subscribe({
      next: (d) => {
        this.device.set(d);
        this.form.patchValue({
          name: d.name,
          deviceId: d.deviceId,
          ipAddress: d.ipAddress,
          port: d.port,
          serialNumber: d.serialNumber,
          location: d.location ?? '',
          model: d.model ?? '',
          isActive: d.isActive,
          notes: d.notes ?? '',
        });
        this.loading.set(false);
        this.checkStatus();
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the device.');
        this.router.navigate(['/hr/zkteco']);
      },
    });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fill in all required fields with valid values.');
      return;
    }
    const v = this.form.getRawValue();
    const body: ZktecoDeviceRequest = {
      name: v.name.trim(),
      deviceId: blankToNull(v.deviceId),
      serialNumber: v.serialNumber.trim(),
      ipAddress: v.ipAddress.trim(),
      port: numberOrNull(v.port),
      location: blankToNull(v.location),
      model: blankToNull(v.model),
      isActive: v.isActive,
      notes: blankToNull(v.notes),
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.devices.update(id, body) : this.devices.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(id ? ['/hr/zkteco', r.data.id] : ['/hr/zkteco']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  /** Tests the saved connection settings of the device. */
  protected testConnection(): void {
    const d = this.device();
    if (!d) {
      return;
    }
    if (this.form.dirty) {
      this.notify.info('The test uses the saved settings. Save your changes first to test them.');
    }
    this.testing.set(true);
    this.testResult.set(null);
    this.devices.testConnection(d.id).subscribe({
      next: (r) => {
        this.testing.set(false);
        this.testResult.set(r);
      },
      error: (err) => {
        this.testing.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected checkStatus(): void {
    const d = this.device();
    if (!d) {
      return;
    }
    this.statusLoading.set(true);
    this.devices.realTimeStatus(d.id).subscribe({
      next: (s) => {
        this.status.set(s);
        this.statusLoading.set(false);
      },
      error: (err) => {
        this.statusLoading.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async addAllEmployees(): Promise<void> {
    const d = this.device();
    if (!d) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Add all employees',
      message: `Write all active employees to ${d.name}? Missing biometric credentials are generated first.`,
      variant: 'primary',
      confirmText: 'Add Employees',
    });
    if (!ok) {
      return;
    }
    this.working.set(true);
    this.devices.syncUsers(d.id).subscribe({
      next: (r: UserSyncResult) => {
        this.working.set(false);
        if (r.success) {
          this.notify.success(r.message);
        } else {
          this.notify.warning(`${r.message}${r.errors.length ? ': ' + r.errors.slice(0, 3).join('; ') : ''}`);
        }
      },
      error: (err) => {
        this.working.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async clearDeviceData(): Promise<void> {
    const d = this.device();
    if (!d) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Clear device data',
      message: `Delete every attendance punch stored on ${d.name}? Punches that were not synced yet are lost. Attendance already imported into the system is kept. This action cannot be undone.`,
      variant: 'danger',
      confirmText: 'Clear Device Data',
    });
    if (!ok) {
      return;
    }
    this.working.set(true);
    this.devices.clearDeviceLog(d.id).subscribe({
      next: (r) => {
        this.working.set(false);
        this.notify.success(r.message);
      },
      error: (err) => {
        this.working.set(false);
        this.notify.httpError(err);
      },
    });
  }
}
