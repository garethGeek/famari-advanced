import { Component, OnInit, effect, inject, input, output, signal, untracked } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Lookup } from '../../../core/models/api.models';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { TRIP_STATUSES, VehicleTripRequest, VehicleTripStatus } from '../models/tracking.models';
import { VehicleTripService } from '../services/vehicle-trip.service';
import { blankToNull, isoDateTime, toNumberOrNull } from '../utils/tracking-utils';

/** End time must be after the start time. */
function timeOrder(group: AbstractControl): ValidationErrors | null {
  const start = group.get('startTime')?.value as string;
  const end = group.get('endTime')?.value as string;
  return start && end && end <= start ? { timeOrder: true } : null;
}

/** Record a trip manually (PHP tracking/trips/create.blade.php). */
@Component({
  selector: 'app-trip-form-modal',
  imports: [ReactiveFormsModule, ModalComponent, FieldErrorComponent],
  templateUrl: './trip-form-modal.component.html',
})
export class TripFormModalComponent implements OnInit {
  private readonly trips = inject(VehicleTripService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly open = input(false);
  readonly vehicles = input<Lookup[]>([]);
  readonly drivers = input<Lookup[]>([]);
  /** Vehicle to preselect. */
  readonly vehicleId = input<number | null>(null);
  readonly closed = output<void>();
  readonly saved = output<number>();

  protected readonly statuses = TRIP_STATUSES;
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group(
    {
      vehicleId: this.fb.control<number | null>(null, Validators.required),
      driverId: this.fb.control<number | null>(null),
      startTime: ['', Validators.required],
      endTime: [''],
      distanceKm: this.fb.control<number | null>(null, [Validators.min(0), Validators.max(99999999.99)]),
      fuelConsumed: this.fb.control<number | null>(null, [Validators.min(0), Validators.max(99999999.99)]),
      status: this.fb.control<VehicleTripStatus | null>(null),
      origin: ['', Validators.maxLength(500)],
      destination: ['', Validators.maxLength(500)],
      notes: ['', Validators.maxLength(5000)],
    },
    { validators: timeOrder },
  );

  constructor() {
    effect(() => {
      const open = this.open();
      const vehicleId = this.vehicleId();
      if (open) {
        untracked(() => this.reset(vehicleId));
      }
    });
  }

  ngOnInit(): void {
    this.reset(this.vehicleId());
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: VehicleTripRequest = {
      vehicleId: Number(v.vehicleId),
      driverId: v.driverId ? Number(v.driverId) : null,
      startTime: this.withSeconds(v.startTime),
      endTime: v.endTime ? this.withSeconds(v.endTime) : null,
      distanceKm: toNumberOrNull(v.distanceKm),
      fuelConsumed: toNumberOrNull(v.fuelConsumed),
      status: v.status,
      origin: blankToNull(v.origin),
      destination: blankToNull(v.destination),
      notes: blankToNull(v.notes),
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.trips.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.saved.emit(r.data.id);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private reset(vehicleId: number | null): void {
    this.form.reset({
      vehicleId,
      driverId: null,
      startTime: isoDateTime(new Date()).slice(0, 16),
      endTime: '',
      distanceKm: null,
      fuelConsumed: null,
      status: null,
      origin: '',
      destination: '',
      notes: '',
    });
    this.serverErrors.set({});
  }

  /** datetime-local gives yyyy-MM-ddTHH:mm. */
  private withSeconds(value: string): string {
    return value.length === 16 ? `${value}:00` : value;
  }
}
