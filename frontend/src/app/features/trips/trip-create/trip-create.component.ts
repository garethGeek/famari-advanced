import { Component, OnInit, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { TripCreateRequest } from '../models/trip.models';
import { TripService } from '../services/trip.service';
import { lookupLabel, toNumberOrNull } from '../utils/trip-form.utils';

/** End date (when given) must not be before the start date (PHP rule end_date after_or_equal:start_date). */
function endNotBeforeStart(group: AbstractControl): ValidationErrors | null {
  const start = group.get('startDate')?.value as string;
  const end = group.get('endDate')?.value as string;
  return start && end && end < start ? { endBeforeStart: true } : null;
}

/** PHP trips/create.blade.php */
@Component({
  selector: 'app-trip-create',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent],
  templateUrl: './trip-create.component.html',
})
export class TripCreateComponent implements OnInit {
  private readonly trips = inject(TripService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly label = lookupLabel;
  protected readonly vehicles = signal<Lookup[] | null>(null);
  protected readonly drivers = signal<Lookup[] | null>(null);
  protected readonly customers = signal<Lookup[] | null>(null);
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
      purpose: ['', Validators.maxLength(500)],
      startDate: ['', Validators.required],
      startTime: ['', Validators.required],
      distance: this.fb.control<number | null>(null, Validators.min(0)),
      endDate: [''],
      endTime: [''],
      totalCost: this.fb.control<number | null>(null, Validators.min(0)),
    },
    { validators: endNotBeforeStart },
  );

  ngOnInit(): void {
    // Same lists as PHP TripController::create: available vehicles, active drivers, all customers
    this.lookups.vehicles({ status: 'AVAILABLE' }).subscribe({
      next: (v) => this.vehicles.set(v),
      error: (e) => {
        this.vehicles.set([]);
        this.notify.httpError(e, 'Could not load vehicles.');
      },
    });
    this.lookups.drivers({ status: 'ACTIVE' }).subscribe({
      next: (d) => this.drivers.set(d),
      error: (e) => {
        this.drivers.set([]);
        this.notify.httpError(e, 'Could not load drivers.');
      },
    });
    this.lookups.customers().subscribe({
      next: (c) => this.customers.set(c),
      error: (e) => {
        this.customers.set([]);
        this.notify.httpError(e, 'Could not load customers.');
      },
    });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please correct the errors below and try again.');
      return;
    }
    const v = this.form.getRawValue();
    const body: TripCreateRequest = {
      vehicleId: v.vehicleId as number,
      driverId: v.driverId as number,
      customerId: v.customerId as number,
      origin: v.origin.trim(),
      destination: v.destination.trim(),
      startDate: v.startDate,
      startTime: v.startTime,
      endDate: v.endDate || null,
      endTime: v.endDate && v.endTime ? v.endTime : null,
      distance: toNumberOrNull(v.distance),
      totalCost: toNumberOrNull(v.totalCost),
      purpose: v.purpose.trim() || null,
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.trips.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        if (r.description.includes('SMS failed')) {
          this.notify.warning(r.description);
        } else {
          this.notify.success(r.description);
        }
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
