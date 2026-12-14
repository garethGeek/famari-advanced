import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { DRIVER_STATUSES, Driver, DriverCreateRequest, DriverEmployee, DriverStatus, DriverType, DriverUpdateRequest } from '../models/driver.models';
import { DriverService } from '../services/driver.service';
import { blankToNull, todayIso } from '../utils/fleet-form.utils';

/** The licence must expire after today (PHP rule after:today). Reported as a `min` error for the field-error text. */
function afterToday(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = control.value as string;
    const min = todayIso(1);
    return value && value < min ? { min: { min, actual: value } } : null;
  };
}

/**
 * PHP views fleet/drivers/create (staff or external driver) and fleet/drivers/edit.
 * Route: /fleet/drivers/new and /fleet/drivers/:id/edit
 */
@Component({
  selector: 'app-driver-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './driver-form.component.html',
})
export class DriverFormComponent implements OnInit {
  private readonly drivers = inject(DriverService);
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
  protected readonly driver = signal<Driver | null>(null);

  protected readonly driverType = signal<DriverType>('EXTERNAL');
  protected readonly employees = signal<DriverEmployee[]>([]);
  protected readonly employeesLoading = signal(false);
  protected readonly statuses = DRIVER_STATUSES;
  protected readonly minExpiry = todayIso(1);

  protected readonly form = this.fb.group({
    employeeId: this.fb.control<number | null>(null),
    firstName: ['', Validators.maxLength(255)],
    lastName: ['', Validators.maxLength(255)],
    email: ['', [Validators.email, Validators.maxLength(255)]],
    phone: ['', Validators.maxLength(20)],
    licenseNumber: ['', [Validators.required, Validators.maxLength(255)]],
    licenseExpiry: ['', [Validators.required, afterToday()]],
    status: this.fb.control<DriverStatus | ''>('', Validators.required),
  });

  private readonly employeeId = toSignal(this.form.controls.employeeId.valueChanges, { initialValue: null });
  protected readonly selectedEmployee = computed(() => this.employees().find((e) => e.id === this.employeeId()) ?? null);

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.applyNameRules(true);
      this.load(id);
    } else {
      this.setDriverType('EXTERNAL');
      this.loadEmployees();
    }
  }

  protected setDriverType(type: DriverType): void {
    this.driverType.set(type);
    const c = this.form.controls;
    if (type === 'EMPLOYEE') {
      c.employeeId.setValidators(Validators.required);
      // PHP clears the external fields when switching to an employee
      c.firstName.reset();
      c.lastName.reset();
      c.phone.reset();
      c.email.reset();
      this.applyNameRules(false);
    } else {
      c.employeeId.clearValidators();
      c.employeeId.reset(null);
      this.applyNameRules(true);
    }
    c.employeeId.updateValueAndValidity();
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fix the highlighted fields.');
      return;
    }
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    const request = id ? this.drivers.update(id, this.updateBody()) : this.drivers.create(this.createBody());
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/fleet/drivers']);
      },
      error: (err) => {
        this.saving.set(false);
        const errors = fieldErrors(err);
        errors['firstName'] ??= errors['firstNameProvided'];
        errors['lastName'] ??= errors['lastNameProvided'];
        this.serverErrors.set(errors);
        this.notify.httpError(err);
      },
    });
  }

  private applyNameRules(required: boolean): void {
    for (const control of [this.form.controls.firstName, this.form.controls.lastName]) {
      control.setValidators(required ? [Validators.required, Validators.maxLength(255)] : [Validators.maxLength(255)]);
      control.updateValueAndValidity();
    }
  }

  private loadEmployees(): void {
    this.employeesLoading.set(true);
    this.drivers.availableEmployees().subscribe({
      next: (list) => {
        this.employees.set(list);
        this.employeesLoading.set(false);
      },
      error: (err) => {
        this.employeesLoading.set(false);
        this.notify.httpError(err, 'Could not load the employees.');
      },
    });
  }

  private load(id: string): void {
    this.loading.set(true);
    this.drivers.get(id).subscribe({
      next: (d) => {
        this.driver.set(d);
        this.form.reset({
          employeeId: d.employeeId,
          firstName: d.firstName,
          lastName: d.lastName,
          email: d.email ?? '',
          phone: d.phone ?? '',
          licenseNumber: d.licenseNumber,
          licenseExpiry: d.licenseExpiry,
          status: d.status,
        });
        // An expired licence must be renewed when editing (PHP after:today); show it at once.
        this.form.controls.licenseExpiry.markAsTouched();
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the driver.');
        this.router.navigate(['/fleet/drivers']);
      },
    });
  }

  private createBody(): DriverCreateRequest {
    const v = this.form.getRawValue();
    const common = { licenseNumber: v.licenseNumber.trim(), licenseExpiry: v.licenseExpiry, status: v.status };
    if (this.driverType() === 'EMPLOYEE') {
      return { employeeId: v.employeeId, firstName: null, lastName: null, email: null, phone: null, ...common };
    }
    return {
      employeeId: null,
      firstName: v.firstName.trim(),
      lastName: v.lastName.trim(),
      email: blankToNull(v.email),
      phone: blankToNull(v.phone),
      ...common,
    };
  }

  private updateBody(): DriverUpdateRequest {
    const v = this.form.getRawValue();
    return {
      firstName: v.firstName.trim(),
      lastName: v.lastName.trim(),
      email: blankToNull(v.email),
      phone: blankToNull(v.phone),
      licenseNumber: v.licenseNumber.trim(),
      licenseExpiry: v.licenseExpiry,
      status: v.status,
    };
  }
}
