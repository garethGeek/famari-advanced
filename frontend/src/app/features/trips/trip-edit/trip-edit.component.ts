import { Component, DestroyRef, OnInit, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { HumanizePipe, humanize } from '../../../shared/pipes/humanize.pipe';
import { TRIP_STATUSES, TripDto, TripStatus, TripUpdateRequest } from '../models/trip.models';
import { TripService } from '../services/trip.service';
import { addHours, lookupLabel, toApiDateTime, toDateTimeInput, toNumberOrNull } from '../utils/trip-form.utils';

/** Expected delivery must be after pickup (PHP rule expected_delivery_date after:pickup_date). */
function deliveryAfterPickup(group: AbstractControl): ValidationErrors | null {
  const pickup = group.get('departureTime')?.value as string;
  const delivery = group.get('arrivalTime')?.value as string;
  return pickup && delivery && delivery <= pickup ? { deliveryBeforePickup: true } : null;
}

/** PHP trips/edit.blade.php */
@Component({
  selector: 'app-trip-edit',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent, HumanizePipe],
  templateUrl: './trip-edit.component.html',
})
export class TripEditComponent implements OnInit {
  /** Route parameter :id */
  readonly id = input.required<string>();

  private readonly trips = inject(TripService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly label = lookupLabel;
  protected readonly statuses = TRIP_STATUSES;
  protected readonly trip = signal<TripDto | null>(null);
  protected readonly loadFailed = signal(false);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly drivers = signal<Lookup[]>([]);
  protected readonly customers = signal<Lookup[]>([]);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group(
    {
      vehicleId: this.fb.control<number | null>(null, Validators.required),
      driverId: this.fb.control<number | null>(null, Validators.required),
      customerId: this.fb.control<number | null>(null, Validators.required),
      origin: ['', [Validators.required, Validators.maxLength(255)]],
      destination: ['', [Validators.required, Validators.maxLength(255)]],
      departureTime: ['', Validators.required],
      arrivalTime: ['', Validators.required],
      status: this.fb.control<TripStatus>('SCHEDULED', Validators.required),
      cargoWeight: this.fb.control<number | null>(0, [Validators.required, Validators.min(0)]),
      totalCost: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
      distance: this.fb.control<number | null>(null, Validators.min(0)),
      cargoDescription: ['', [Validators.required, Validators.maxLength(5000)]],
      fuelCost: this.fb.control<number | null>(null, Validators.min(0)),
    },
    { validators: deliveryAfterPickup },
  );

  ngOnInit(): void {
    this.trips.get(this.id()).subscribe({
      next: (t) => {
        this.trip.set(t);
        this.form.reset(
          {
            vehicleId: t.vehicleId,
            driverId: t.driverId,
            customerId: t.customerId,
            origin: t.origin,
            destination: t.destination,
            departureTime: toDateTimeInput(t.departureTime),
            arrivalTime: toDateTimeInput(t.arrivalTime),
            status: t.status,
            cargoWeight: t.cargoWeight ?? 0,
            totalCost: t.totalCost,
            distance: t.distance,
            cargoDescription: t.notes ?? '',
            fuelCost: t.fuelCost,
          },
          { emitEvent: false },
        );
      },
      error: (err) => {
        this.loadFailed.set(true);
        this.notify.httpError(err, 'Could not load the trip.');
      },
    });
    // PHP edit form lists all vehicles, drivers and customers
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e, 'Could not load vehicles.') });
    this.lookups.drivers().subscribe({ next: (d) => this.drivers.set(d), error: (e) => this.notify.httpError(e, 'Could not load drivers.') });
    this.lookups.customers().subscribe({ next: (c) => this.customers.set(c), error: (e) => this.notify.httpError(e, 'Could not load customers.') });

    // PHP: changing the pickup date proposes a delivery date 24 hours later
    this.form.controls.departureTime.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((value) => {
      if (value) {
        const proposed = addHours(value, 24);
        if (proposed) {
          this.form.controls.arrivalTime.setValue(proposed);
        }
      }
    });
  }

  protected async save(): Promise<void> {
    this.tick.update((n) => n + 1);
    const trip = this.trip();
    if (!trip) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fill in all required fields.');
      return;
    }
    const v = this.form.getRawValue();
    if (v.status !== trip.status) {
      const ok = await this.confirm.ask({
        title: 'Change trip status',
        message: `Change the status from "${humanize(trip.status)}" to "${humanize(v.status)}"? The driver and the customer will be notified by SMS.`,
        variant: v.status === 'CANCELLED' ? 'danger' : 'primary',
        confirmText: 'Update Trip',
      });
      if (!ok) {
        return;
      }
    }
    const body: TripUpdateRequest = {
      vehicleId: v.vehicleId as number,
      driverId: v.driverId as number,
      customerId: v.customerId as number,
      origin: v.origin.trim(),
      destination: v.destination.trim(),
      departureTime: toApiDateTime(v.departureTime),
      arrivalTime: toApiDateTime(v.arrivalTime),
      status: v.status,
      cargoDescription: v.cargoDescription.trim(),
      cargoWeight: toNumberOrNull(v.cargoWeight) ?? 0,
      totalCost: toNumberOrNull(v.totalCost) ?? 0,
      distance: toNumberOrNull(v.distance),
      fuelCost: toNumberOrNull(v.fuelCost),
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.trips.update(trip.id, body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/trips']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
