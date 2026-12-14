import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import {
  TrailerRequest,
  VEHICLE_FUEL_TYPES,
  VEHICLE_STATUSES,
  VEHICLE_TYPES,
  Vehicle,
  VehicleFuelType,
  VehicleRequest,
  VehicleStatus,
  VehicleType,
} from '../models/vehicle.models';
import { VehicleService } from '../services/vehicle.service';
import { blankToNull, numberOrNull } from '../utils/fleet-form.utils';

const MIN_YEAR = 1900;

/**
 * PHP views fleet/vehicles/create (with the optional trailer section) and fleet/vehicles/edit.
 * Route: /fleet/vehicles/new and /fleet/vehicles/:id/edit
 */
@Component({
  selector: 'app-vehicle-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './vehicle-form.component.html',
})
export class VehicleFormComponent implements OnInit {
  private readonly vehicles = inject(VehicleService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  /** Route parameter (edit mode). */
  readonly id = input<string>();

  protected readonly isEdit = computed(() => !!this.id());
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly vehicle = signal<Vehicle | null>(null);

  protected readonly statuses = VEHICLE_STATUSES;
  protected readonly types = VEHICLE_TYPES;
  protected readonly fuelTypes = VEHICLE_FUEL_TYPES;
  protected readonly minYear = MIN_YEAR;
  protected readonly maxYear = new Date().getFullYear() + 1;

  protected readonly form = this.fb.group({
    make: ['', [Validators.required, Validators.maxLength(100)]],
    model: ['', [Validators.required, Validators.maxLength(100)]],
    year: this.fb.control<number | null>(null, [Validators.required, Validators.min(MIN_YEAR), Validators.max(this.maxYear)]),
    type: this.fb.control<VehicleType | ''>('', Validators.required),
    registrationNumber: ['', [Validators.required, Validators.maxLength(255)]],
    chassisNumber: ['', [Validators.required, Validators.maxLength(255)]],
    fuelType: this.fb.control<VehicleFuelType | ''>('', Validators.required),
    status: this.fb.control<VehicleStatus | ''>('', Validators.required),
    capacity: this.fb.control<number | null>(null, Validators.min(0)),
    currentMileage: this.fb.control<number | null>(0, Validators.min(0)),
    color: ['', Validators.maxLength(50)],
    engineNumber: ['', Validators.maxLength(255)],
    purchasePrice: this.fb.control<number | null>(null, Validators.min(0)),
    purchaseDate: [''],
    insuranceProvider: ['', Validators.maxLength(100)],
    insurancePolicyNumber: ['', Validators.maxLength(255)],
    insuranceExpiry: [''],
    registrationExpiry: [''],
    fitnessExpiry: [''],
    notes: [''],
  });

  /** "Also register a trailer for this vehicle" (create only). */
  protected readonly registerTrailer = this.fb.control(false);

  protected readonly trailer = this.fb.group({
    make: ['', [Validators.required, Validators.maxLength(100)]],
    model: ['', [Validators.required, Validators.maxLength(100)]],
    year: this.fb.control<number | null>(null, [Validators.required, Validators.min(MIN_YEAR), Validators.max(this.maxYear)]),
    registrationNumber: ['', [Validators.required, Validators.maxLength(255)]],
    chassisNumber: ['', [Validators.required, Validators.maxLength(255)]],
    capacity: this.fb.control<number | null>(null, Validators.min(0)),
    status: this.fb.control<VehicleStatus | ''>('', Validators.required),
    color: ['', Validators.maxLength(50)],
    purchasePrice: this.fb.control<number | null>(null, Validators.min(0)),
    purchaseDate: [''],
    insuranceProvider: ['', Validators.maxLength(100)],
    insuranceExpiry: [''],
    registrationExpiry: [''],
    fitnessExpiry: [''],
    notes: [''],
  });

  protected readonly trailerOpen = signal(false);

  ngOnInit(): void {
    this.trailer.disable();
    const id = this.id();
    if (id) {
      this.load(id);
    }
  }

  protected toggleTrailer(checked: boolean): void {
    this.registerTrailer.setValue(checked);
    this.trailerOpen.set(checked);
    if (checked) {
      this.trailer.enable();
    } else {
      // PHP clears the trailer fields when the box is unticked
      this.trailer.reset();
      this.trailer.disable();
    }
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    const withTrailer = !this.isEdit() && this.registerTrailer.value;
    if (this.form.invalid || (withTrailer && this.trailer.invalid)) {
      this.form.markAllAsTouched();
      this.trailer.markAllAsTouched();
      this.notify.warning('Please fill in all required fields.');
      return;
    }
    const body = this.vehicleBody();
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    const request = id
      ? this.vehicles.update(id, body)
      : this.vehicles.createWithTrailer({ ...body, registerTrailer: withTrailer, trailer: withTrailer ? this.trailerBody() : null });
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/fleet/vehicles']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private load(id: string): void {
    this.loading.set(true);
    this.vehicles.get(id).subscribe({
      next: (v) => {
        this.vehicle.set(v);
        this.form.reset({
          make: v.make,
          model: v.model,
          year: v.year,
          type: v.type,
          registrationNumber: v.registrationNumber,
          chassisNumber: v.chassisNumber,
          fuelType: v.fuelType,
          status: v.status,
          capacity: v.capacity,
          currentMileage: v.currentMileage,
          color: v.color ?? '',
          engineNumber: v.engineNumber ?? '',
          purchasePrice: v.purchasePrice,
          purchaseDate: v.purchaseDate ?? '',
          insuranceProvider: v.insuranceProvider ?? '',
          insurancePolicyNumber: v.insurancePolicyNumber ?? '',
          insuranceExpiry: v.insuranceExpiry ?? '',
          registrationExpiry: v.registrationExpiry ?? '',
          fitnessExpiry: v.fitnessExpiry ?? '',
          notes: v.notes ?? '',
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the vehicle.');
        this.router.navigate(['/fleet/vehicles']);
      },
    });
  }

  private vehicleBody(): VehicleRequest {
    const v = this.form.getRawValue();
    return {
      make: v.make.trim(),
      model: v.model.trim(),
      year: numberOrNull(v.year),
      registrationNumber: v.registrationNumber.trim(),
      chassisNumber: v.chassisNumber.trim(),
      fuelType: v.fuelType,
      type: v.type,
      capacity: numberOrNull(v.capacity),
      status: v.status,
      currentMileage: numberOrNull(v.currentMileage),
      color: blankToNull(v.color),
      engineNumber: blankToNull(v.engineNumber),
      purchasePrice: numberOrNull(v.purchasePrice),
      purchaseDate: blankToNull(v.purchaseDate),
      insuranceProvider: blankToNull(v.insuranceProvider),
      insurancePolicyNumber: blankToNull(v.insurancePolicyNumber),
      insuranceExpiry: blankToNull(v.insuranceExpiry),
      registrationExpiry: blankToNull(v.registrationExpiry),
      fitnessExpiry: blankToNull(v.fitnessExpiry),
      notes: blankToNull(v.notes),
    };
  }

  private trailerBody(): TrailerRequest {
    const t = this.trailer.getRawValue();
    return {
      make: t.make.trim(),
      model: t.model.trim(),
      year: numberOrNull(t.year),
      registrationNumber: t.registrationNumber.trim(),
      chassisNumber: t.chassisNumber.trim(),
      capacity: numberOrNull(t.capacity),
      status: t.status,
      color: blankToNull(t.color),
      purchasePrice: numberOrNull(t.purchasePrice),
      purchaseDate: blankToNull(t.purchaseDate),
      insuranceProvider: blankToNull(t.insuranceProvider),
      insuranceExpiry: blankToNull(t.insuranceExpiry),
      registrationExpiry: blankToNull(t.registrationExpiry),
      fitnessExpiry: blankToNull(t.fitnessExpiry),
      notes: blankToNull(t.notes),
    };
  }
}
