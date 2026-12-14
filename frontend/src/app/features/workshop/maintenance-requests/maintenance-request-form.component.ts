import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { REQUEST_PRIORITIES, REQUEST_TYPES, TYPE_FOR_PRIORITY, todayIso, toIsoDate } from '../models/maintenance-options';
import {
  MaintenanceRequestPriority,
  MaintenanceRequestRequest,
  MaintenanceRequestType,
} from '../models/maintenance-request.models';
import { MaintenanceRequestService } from '../services/maintenance-request.service';

/** PHP workshop/requests/create.blade.php (with its priority -> type / scheduled date helpers). */
@Component({
  selector: 'app-maintenance-request-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent],
  templateUrl: './maintenance-request-form.component.html',
})
export class MaintenanceRequestFormComponent implements OnInit {
  private readonly requests = inject(MaintenanceRequestService);
  private readonly lookups = inject(LookupService);
  private readonly auth = inject(AuthService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly priorities = REQUEST_PRIORITIES;
  protected readonly types = REQUEST_TYPES;
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    vehicleId: this.fb.control<number | null>(null, Validators.required),
    requestedBy: [this.auth.user()?.name ?? '', [Validators.required, Validators.maxLength(255)]],
    priority: this.fb.control<MaintenanceRequestPriority | ''>('', Validators.required),
    maintenanceType: this.fb.control<MaintenanceRequestType | ''>('', Validators.required),
    scheduledDate: [todayIso()],
    estimatedHours: this.fb.control<number | null>(null, [Validators.min(0), Validators.max(200)]),
    description: ['', [Validators.required, Validators.maxLength(10000)]],
  });

  ngOnInit(): void {
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
  }

  /** Suggests a type for the priority and pulls the date in for urgent (today) / high (within 3 days) requests. */
  protected onPriorityChange(): void {
    const { priority, maintenanceType, scheduledDate } = this.form.getRawValue();
    if (priority && !maintenanceType) {
      this.form.controls.maintenanceType.setValue(TYPE_FOR_PRIORITY[priority] as MaintenanceRequestType);
    }
    if (!priority || !scheduledDate) {
      return;
    }
    const latest = new Date();
    if (priority === 'URGENT') {
      latest.setDate(latest.getDate() + 1);
      if (scheduledDate > toIsoDate(latest)) {
        this.form.controls.scheduledDate.setValue(todayIso());
      }
    } else if (priority === 'HIGH') {
      latest.setDate(latest.getDate() + 3);
      if (scheduledDate > toIsoDate(latest)) {
        this.form.controls.scheduledDate.setValue(toIsoDate(latest));
      }
    }
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: MaintenanceRequestRequest = {
      vehicleId: v.vehicleId!,
      requestedBy: v.requestedBy.trim(),
      description: v.description,
      priority: v.priority as MaintenanceRequestPriority,
      maintenanceType: v.maintenanceType as MaintenanceRequestType,
      scheduledDate: v.scheduledDate || null,
      estimatedHours: v.estimatedHours,
      notes: null,
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.requests.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/workshop/requests', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
