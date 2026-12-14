import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { MAINTENANCE_RECORD_TYPES, todayIso } from '../models/maintenance-options';
import { MaintenanceRecordRequest } from '../models/maintenance-record.models';
import { MaintenanceRecordService } from '../services/maintenance-record.service';

/** PHP workshop/maintenance/create.blade.php and edit.blade.php (same form). */
@Component({
  selector: 'app-maintenance-record-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './maintenance-record-form.component.html',
})
export class MaintenanceRecordFormComponent implements OnInit {
  /** Route parameter :id (edit only). */
  readonly id = input<string>();

  private readonly records = inject(MaintenanceRecordService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly editing = computed(() => !!this.id());
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly types = MAINTENANCE_RECORD_TYPES;
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    vehicleId: this.fb.control<number | null>(null, Validators.required),
    serviceDate: [todayIso(), Validators.required],
    type: ['', [Validators.required, Validators.maxLength(255)]],
    mileage: this.fb.control<number | null>(null, Validators.min(0)),
    cost: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    serviceProvider: ['', Validators.maxLength(255)],
    description: ['', Validators.required],
    nextServiceDate: [''],
  });

  ngOnInit(): void {
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
    const id = this.id();
    if (id) {
      this.loading.set(true);
      this.records.get(id).subscribe({
        next: (r) => {
          this.form.reset({
            vehicleId: r.vehicleId,
            serviceDate: r.serviceDate,
            type: r.type,
            mileage: r.mileage,
            cost: r.cost,
            serviceProvider: r.serviceProvider ?? '',
            description: r.description,
            nextServiceDate: r.nextServiceDate ?? '',
          });
          this.loading.set(false);
        },
        error: (err) => {
          this.loading.set(false);
          this.notify.httpError(err, 'Could not load the maintenance record.');
        },
      });
    }
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    const v = this.form.getRawValue();
    if (v.nextServiceDate && v.serviceDate && v.nextServiceDate <= v.serviceDate) {
      this.serverErrors.set({ nextServiceDate: 'The next service date must be a date after the service date.' });
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const body: MaintenanceRecordRequest = {
      vehicleId: v.vehicleId!,
      type: v.type,
      description: v.description,
      cost: v.cost!,
      serviceDate: v.serviceDate,
      nextServiceDate: v.nextServiceDate || null,
      mileage: v.mileage,
      serviceProvider: v.serviceProvider || null,
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.records.update(id, body) : this.records.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(id ? ['/workshop/maintenance', id] : ['/workshop/maintenance']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
