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
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { JOB_CARD_PRIORITIES, JobCardDefaults, JobCardDto, JobCardPriority, JobCardRequest } from './job-card.models';
import { JobCardService } from './job-card.service';

/**
 * PHP workshop/job-cards/create and edit. Route "job-cards/new" (optional ?maintenanceRequestId=
 * pre-fills from a maintenance request) and "job-cards/:id/edit".
 */
@Component({
  selector: 'app-job-card-form',
  imports: [ReactiveFormsModule, RouterLink, HumanizePipe, PageHeaderComponent, LoadingComponent, FieldErrorComponent],
  templateUrl: './job-card-form.component.html',
})
export class JobCardFormComponent implements OnInit {
  /** Route parameter (edit mode). */
  readonly id = input<string>();
  /** Query parameter (new job card from a maintenance request). */
  readonly maintenanceRequestId = input<string>();

  private readonly jobCards = inject(JobCardService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly isEdit = computed(() => !!this.id());
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly jobCard = signal<JobCardDto | null>(null);
  protected readonly defaults = signal<JobCardDefaults | null>(null);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly employees = signal<Lookup[]>([]);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly priorities = JOB_CARD_PRIORITIES;

  protected readonly form = this.fb.group({
    vehicleId: this.fb.control<number | null>(null, Validators.required),
    priority: this.fb.control<JobCardPriority>('MEDIUM', Validators.required),
    assignedToId: this.fb.control<number | null>(null),
    title: ['', [Validators.required, Validators.maxLength(255)]],
    estimatedHours: this.fb.control<number | null>(null, Validators.min(0)),
    currentMileage: this.fb.control<number | null>(null, Validators.min(0)),
    estimatedCost: this.fb.control<number | null>(null, Validators.min(0)),
    description: ['', Validators.required],
    diagnosis: [''],
    notes: [''],
  });

  ngOnInit(): void {
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
    this.lookups.employees().subscribe({ next: (e) => this.employees.set(e), error: (e) => this.notify.httpError(e) });
    const id = this.id();
    if (id) {
      this.loadJobCard(id);
    } else if (this.maintenanceRequestId()) {
      this.loadDefaults(this.maintenanceRequestId()!);
    }
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: JobCardRequest = {
      vehicleId: v.vehicleId!,
      maintenanceRequestId: this.defaults()?.maintenanceRequestId ?? null,
      assignedToId: v.assignedToId,
      title: v.title.trim(),
      description: v.description.trim(),
      priority: v.priority,
      diagnosis: v.diagnosis || null,
      estimatedCost: v.estimatedCost,
      estimatedHours: v.estimatedHours,
      currentMileage: v.currentMileage,
      notes: v.notes || null,
    };
    const editing = this.jobCard();
    this.saving.set(true);
    this.serverErrors.set({});
    const request = editing ? this.jobCards.update(editing.id, body) : this.jobCards.create(body);
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/workshop/job-cards', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private loadJobCard(id: string): void {
    this.loading.set(true);
    this.jobCards.get(id).subscribe({
      next: (jc) => {
        this.loading.set(false);
        if (!jc.canEdit) {
          this.notify.error('Cannot edit job card that is in progress or completed.');
          this.router.navigate(['/workshop/job-cards', jc.id]);
          return;
        }
        this.jobCard.set(jc);
        this.form.reset({
          vehicleId: jc.vehicleId,
          priority: jc.priority,
          assignedToId: jc.assignedToId,
          title: jc.title,
          estimatedHours: jc.estimatedHours,
          currentMileage: jc.currentMileage,
          estimatedCost: jc.estimatedCost,
          description: jc.description,
          diagnosis: jc.diagnosis ?? '',
          notes: jc.notes ?? '',
        });
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the job card.');
        this.router.navigate(['/workshop/job-cards']);
      },
    });
  }

  private loadDefaults(maintenanceRequestId: string): void {
    this.jobCards.defaults(maintenanceRequestId).subscribe({
      next: (d) => {
        this.defaults.set(d);
        this.form.patchValue({
          vehicleId: d.vehicleId,
          title: d.title ?? '',
          description: d.description ?? '',
        });
      },
      error: (err) => this.notify.httpError(err, 'Could not load the maintenance request.'),
    });
  }
}
