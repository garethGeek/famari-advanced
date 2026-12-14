import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import {
  SCHEDULE_PRIORITIES,
  SCHEDULE_STATUSES,
  SCHEDULE_TYPES,
  datePart,
  todayIso,
  toIsoDate,
} from '../models/maintenance-options';
import {
  MaintenanceScheduleCreateRequest,
  MaintenanceSchedulePriority,
  MaintenanceScheduleStatus,
  MaintenanceScheduleUpdateRequest,
} from '../models/maintenance-schedule.models';
import { MaintenanceScheduleService } from '../services/maintenance-schedule.service';

/**
 * PHP workshop/schedules/create.blade.php. Also used to edit a schedule (the PHP list had an edit
 * button without a page); editing adds the status field.
 */
@Component({
  selector: 'app-schedule-form',
  imports: [DatePipe, ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './schedule-form.component.html',
})
export class ScheduleFormComponent implements OnInit {
  /** Route parameter :id (edit only). */
  readonly id = input<string>();

  private readonly schedules = inject(MaintenanceScheduleService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly editing = computed(() => !!this.id());
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly types = SCHEDULE_TYPES;
  protected readonly priorities = SCHEDULE_PRIORITIES;
  protected readonly statuses = SCHEDULE_STATUSES;
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly minDate = this.tomorrow();

  protected readonly form = this.fb.group({
    vehicleId: this.fb.control<number | null>(null, Validators.required),
    scheduleType: ['', [Validators.required, Validators.maxLength(255)]],
    scheduledDate: ['', Validators.required],
    estimatedHours: this.fb.control<number | null>(null, [Validators.min(0), Validators.max(200)]),
    assignedTo: ['', Validators.maxLength(255)],
    priority: this.fb.control<MaintenanceSchedulePriority>('NORMAL'),
    status: this.fb.control<MaintenanceScheduleStatus>('SCHEDULED'),
    description: [''],
  });

  private readonly formValue = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  /** Same calculation as the PHP page script and WorkshopController::calculateNextServiceDate. */
  protected readonly nextServiceDate = computed<Date | null>(() => {
    const v = this.formValue();
    if (!v.scheduleType || !v.scheduledDate) {
      return null;
    }
    const months = this.types.find((t) => t.value === v.scheduleType)?.months ?? 6;
    const [y, m, d] = v.scheduledDate.split('-').map(Number);
    const next = new Date(y, m - 1, d);
    next.setMonth(next.getMonth() + months);
    return next;
  });

  ngOnInit(): void {
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
    const id = this.id();
    if (id) {
      this.loading.set(true);
      this.schedules.get(id).subscribe({
        next: (s) => {
          this.form.reset({
            vehicleId: s.vehicleId,
            scheduleType: s.scheduleType,
            scheduledDate: datePart(s.scheduledDate),
            estimatedHours: s.estimatedHours,
            assignedTo: s.assignedTo ?? '',
            priority: s.priority,
            status: s.status,
            description: s.description ?? '',
          });
          this.loading.set(false);
        },
        error: (err) => {
          this.loading.set(false);
          this.notify.httpError(err, 'Could not load the schedule.');
        },
      });
    }
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    const v = this.form.getRawValue();
    if (!this.editing() && v.scheduledDate && v.scheduledDate <= todayIso()) {
      this.serverErrors.set({ scheduledDate: 'The scheduled date must be a date after today.' });
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const body: MaintenanceScheduleCreateRequest = {
      vehicleId: v.vehicleId!,
      scheduleType: v.scheduleType,
      scheduledDate: v.scheduledDate,
      estimatedHours: v.estimatedHours,
      assignedTo: v.assignedTo || null,
      priority: v.priority,
      description: v.description || null,
    };
    const id = this.id();
    const request = id
      ? this.schedules.update(id, { ...body, status: v.status } as MaintenanceScheduleUpdateRequest)
      : this.schedules.create(body);
    this.saving.set(true);
    this.serverErrors.set({});
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/workshop/schedules']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private tomorrow(): string {
    const d = new Date();
    d.setDate(d.getDate() + 1);
    return toIsoDate(d);
  }
}
