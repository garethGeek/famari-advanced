import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { requisitionStatusColor, requisitionStatusLabel } from '../requisitions/requisition.models';
import { JobCardDto, jobCardPriorityColor, jobCardStatusColor } from './job-card.models';
import { JobCardService } from './job-card.service';

/** PHP workshop/job-cards/show: details, requisitions and the Start / On Hold / Complete actions. */
@Component({
  selector: 'app-job-card-detail',
  imports: [
    DatePipe,
    DecimalPipe,
    ReactiveFormsModule,
    RouterLink,
    MoneyPipe,
    HumanizePipe,
    PageHeaderComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    ModalComponent,
    FieldErrorComponent,
  ],
  templateUrl: './job-card-detail.component.html',
})
export class JobCardDetailComponent implements OnInit {
  /** Route parameter. */
  readonly id = input.required<string>();

  private readonly jobCards = inject(JobCardService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly jobCard = signal<JobCardDto | null>(null);
  protected readonly loading = signal(true);
  protected readonly busy = signal(false);
  protected readonly completeOpen = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly statusColor = jobCardStatusColor;
  protected readonly priorityColor = jobCardPriorityColor;
  protected readonly requisitionColor = requisitionStatusColor;
  protected readonly requisitionLabel = requisitionStatusLabel;

  protected readonly completeForm = this.fb.group({
    workSummary: ['', Validators.required],
    actualCost: this.fb.control<number | null>(null, Validators.min(0)),
    actualHours: this.fb.control<number | null>(null, Validators.min(0)),
    notes: [''],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.jobCards.get(this.id()).subscribe({
      next: (jc) => {
        this.jobCard.set(jc);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the job card.');
      },
    });
  }

  protected async start(jc: JobCardDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Start job card',
      message: `Mark ${jc.jobCardNumber} as in progress?`,
      variant: 'success',
      confirmText: 'Start',
    });
    if (ok) {
      this.run(this.jobCards.markInProgress(jc.id));
    }
  }

  protected async hold(jc: JobCardDto): Promise<void> {
    const reason = await this.confirm.prompt({
      title: 'Mark Job Card As On Hold',
      message: `Put ${jc.jobCardNumber} on hold?`,
      inputLabel: 'Reason for Hold',
      inputRequired: false,
      variant: 'warning',
      confirmText: 'Mark as On Hold',
    });
    if (reason !== null) {
      this.run(this.jobCards.markOnHold(jc.id, reason.trim() || null));
    }
  }

  protected openComplete(): void {
    this.completeForm.reset({ workSummary: '', actualCost: null, actualHours: null, notes: '' });
    this.serverErrors.set({});
    this.completeOpen.set(true);
  }

  protected submitComplete(jc: JobCardDto): void {
    this.tick.update((n) => n + 1);
    if (this.completeForm.invalid) {
      this.completeForm.markAllAsTouched();
      return;
    }
    const v = this.completeForm.getRawValue();
    this.serverErrors.set({});
    this.run(
      this.jobCards.markCompleted(jc.id, {
        workSummary: v.workSummary.trim(),
        actualCost: v.actualCost,
        actualHours: v.actualHours,
        notes: v.notes.trim() || null,
      }),
      () => this.completeOpen.set(false),
    );
  }

  protected async remove(jc: JobCardDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete job card',
      message: `Delete job card ${jc.jobCardNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.busy.set(true);
    this.jobCards.delete(jc.id).subscribe({
      next: (r) => {
        this.busy.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/workshop/job-cards']);
      },
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }

  /** Runs a workflow call and shows the updated job card it returns. */
  private run(request: Observable<ApiResponse<JobCardDto>>, onSuccess?: () => void): void {
    this.busy.set(true);
    request.subscribe({
      next: (r) => {
        this.busy.set(false);
        this.jobCard.set(r.data);
        this.notify.success(r.description);
        onSuccess?.();
      },
      error: (err) => {
        this.busy.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
