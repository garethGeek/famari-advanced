import { Component, OnInit, effect, inject, input, output, signal, untracked } from '@angular/core';
import { AbstractControl, FormGroup, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { FuelSensor, FuelSensorRequest, FuelSensorStatus, SENSOR_STATUSES, SENSOR_TYPES } from '../models/tracking.models';
import { FuelSensorService } from '../services/fuel-sensor.service';
import { blankToNull, toNumberOrNull } from '../utils/tracking-utils';

const MAX_CALIBRATION_POINTS = 200;

/** Max voltage must be above min voltage. */
function voltageRange(group: AbstractControl): ValidationErrors | null {
  const min = toNumberOrNull(group.get('minVoltage')?.value);
  const max = toNumberOrNull(group.get('maxVoltage')?.value);
  return min !== null && max !== null && max <= min ? { voltageRange: true } : null;
}

/** Create / edit form of a fuel level sensor (PHP fuel-sensors/create and edit views). */
@Component({
  selector: 'app-fuel-sensor-form-modal',
  imports: [ReactiveFormsModule, ModalComponent, FieldErrorComponent],
  templateUrl: './fuel-sensor-form-modal.component.html',
})
export class FuelSensorFormModalComponent implements OnInit {
  private readonly sensors = inject(FuelSensorService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly open = input(false);
  /** Sensor being edited; null to create. */
  readonly sensor = input<FuelSensor | null>(null);
  readonly closed = output<void>();
  readonly saved = output<void>();

  protected readonly sensorTypes = SENSOR_TYPES;
  protected readonly statuses = SENSOR_STATUSES;
  protected readonly maxPoints = MAX_CALIBRATION_POINTS;
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly devices = signal<Lookup[]>([]);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group(
    {
      vehicleId: this.fb.control<number | null>(null, Validators.required),
      trackingDeviceId: this.fb.control<number | null>(null),
      sensorId: ['', [Validators.required, Validators.maxLength(255)]],
      sensorType: ['', Validators.required],
      inputNumber: this.fb.control<number | null>(null, [Validators.min(1), Validators.max(255)]),
      tankCapacity: this.fb.control<number | null>(null, [Validators.required, Validators.min(1), Validators.max(999999.99)]),
      minVoltage: this.fb.control<number | null>(0, [Validators.required, Validators.min(0), Validators.max(99.999)]),
      maxVoltage: this.fb.control<number | null>(5, [Validators.required, Validators.min(0), Validators.max(99.999)]),
      status: this.fb.control<FuelSensorStatus>('ACTIVE'),
      notes: ['', Validators.maxLength(5000)],
      calibrationTable: this.fb.array<FormGroup>([]),
    },
    { validators: voltageRange },
  );

  constructor() {
    effect(() => {
      const open = this.open();
      const sensor = this.sensor();
      if (open) {
        untracked(() => this.reset(sensor));
      }
    });
  }

  ngOnInit(): void {
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (err) => this.notify.httpError(err) });
    this.form.controls.vehicleId.valueChanges.subscribe((id) => this.loadDevices(id));
  }

  protected get calibration() {
    return this.form.controls.calibrationTable;
  }

  protected addPoint(voltage: number | null = null, fuelLevel: number | null = null): void {
    if (this.calibration.length >= MAX_CALIBRATION_POINTS) {
      return;
    }
    this.calibration.push(
      this.fb.group({
        voltage: this.fb.control<number | null>(voltage, [Validators.required, Validators.min(0), Validators.max(99.999)]),
        fuelLevel: this.fb.control<number | null>(fuelLevel, [Validators.required, Validators.min(0), Validators.max(100)]),
      }),
    );
  }

  protected removePoint(index: number): void {
    this.calibration.removeAt(index);
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: FuelSensorRequest = {
      vehicleId: Number(v.vehicleId),
      trackingDeviceId: v.trackingDeviceId ? Number(v.trackingDeviceId) : null,
      sensorId: v.sensorId.trim(),
      sensorType: v.sensorType,
      inputNumber: toNumberOrNull(v.inputNumber),
      tankCapacity: Number(v.tankCapacity),
      minVoltage: Number(v.minVoltage),
      maxVoltage: Number(v.maxVoltage),
      status: v.status,
      calibrationTable: (v.calibrationTable as { voltage: number | null; fuelLevel: number | null }[]).map((p) => ({
        voltage: Number(p.voltage),
        fuelLevel: Number(p.fuelLevel),
      })),
      notes: blankToNull(v.notes),
    };
    const editing = this.sensor();
    this.saving.set(true);
    this.serverErrors.set({});
    (editing ? this.sensors.update(editing.id, body) : this.sensors.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.saved.emit();
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private reset(sensor: FuelSensor | null): void {
    this.calibration.clear();
    this.form.reset({
      vehicleId: sensor?.vehicleId ?? null,
      trackingDeviceId: sensor?.trackingDeviceId ?? null,
      sensorId: sensor?.sensorId ?? '',
      sensorType: sensor?.sensorType ?? '',
      inputNumber: sensor?.inputNumber ?? null,
      tankCapacity: sensor?.tankCapacity ?? null,
      minVoltage: sensor?.minVoltage ?? 0,
      maxVoltage: sensor?.maxVoltage ?? 5,
      status: sensor?.status ?? 'ACTIVE',
      notes: sensor?.notes ?? '',
    }, { emitEvent: false });
    for (const p of sensor?.calibrationTable ?? []) {
      this.addPoint(p.voltage, p.fuelLevel);
    }
    this.serverErrors.set({});
    this.loadDevices(sensor?.vehicleId ?? null);
  }

  /** Devices installed in the chosen vehicle (a sensor is wired to that vehicle's tracker). */
  private loadDevices(vehicleId: number | null): void {
    const current = this.form.controls.trackingDeviceId.value;
    if (!vehicleId) {
      this.devices.set([]);
      if (current) {
        this.form.controls.trackingDeviceId.setValue(null);
      }
      return;
    }
    this.lookups.trackingDevices({ vehicleId }).subscribe({
      next: (d) => {
        this.devices.set(d);
        if (current && !d.some((x) => x.id === current)) {
          this.form.controls.trackingDeviceId.setValue(d.length === 1 ? d[0].id : null);
        } else if (!current && d.length === 1) {
          this.form.controls.trackingDeviceId.setValue(d[0].id);
        }
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
