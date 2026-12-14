import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { RequisitionApprovalService } from './requisition-approval.service';
import { RequisitionItemsTableComponent } from './requisition-items-table.component';
import { RequisitionDto, requisitionStatusColor, requisitionStatusLabel } from './requisition.models';
import { ApprovalLevel, RequisitionService } from './requisition.service';

/** PHP workshop/requisitions/show: progress, items, remarks and the workflow buttons. */
@Component({
  selector: 'app-requisition-detail',
  imports: [DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, LoadingComponent, EmptyStateComponent, StatusBadgeComponent, RequisitionItemsTableComponent],
  templateUrl: './requisition-detail.component.html',
})
export class RequisitionDetailComponent implements OnInit {
  /** Route parameter. */
  readonly id = input.required<string>();

  private readonly requisitions = inject(RequisitionService);
  private readonly approval = inject(RequisitionApprovalService);
  private readonly confirm = inject(ConfirmService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);

  protected readonly requisition = signal<RequisitionDto | null>(null);
  protected readonly loading = signal(true);
  protected readonly busy = signal(false);
  protected readonly statusColor = requisitionStatusColor;
  protected readonly statusLabel = requisitionStatusLabel;

  ngOnInit(): void {
    this.requisitions.get(this.id()).subscribe({
      next: (r) => {
        this.requisition.set(r);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the requisition.');
      },
    });
  }

  protected async submit(req: RequisitionDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Submit requisition',
      message: `Submit ${req.requisitionNumber} for manager approval? It can no longer be edited afterwards.`,
      variant: 'primary',
      confirmText: 'Submit',
    });
    if (ok) {
      this.run(this.requisitions.submit(req.id));
    }
  }

  protected async complete(req: RequisitionDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Complete requisition',
      message: `Mark ${req.requisitionNumber} as completed?`,
      variant: 'primary',
      confirmText: 'Complete',
    });
    if (ok) {
      this.run(this.requisitions.complete(req.id));
    }
  }

  protected async approve(level: ApprovalLevel, req: RequisitionDto): Promise<void> {
    this.busy.set(true);
    const updated = await this.approval.approve(level, req);
    this.busy.set(false);
    if (updated) {
      this.requisition.set(updated);
    }
  }

  protected async reject(level: ApprovalLevel, req: RequisitionDto): Promise<void> {
    this.busy.set(true);
    const updated = await this.approval.reject(level, req);
    this.busy.set(false);
    if (updated) {
      this.requisition.set(updated);
    }
  }

  protected async remove(req: RequisitionDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete requisition',
      message: `Delete draft requisition ${req.requisitionNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.busy.set(true);
    this.requisitions.delete(req.id).subscribe({
      next: (r) => {
        this.busy.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/workshop/requisitions']);
      },
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }

  private run(request: Observable<ApiResponse<RequisitionDto>>): void {
    this.busy.set(true);
    request.subscribe({
      next: (r) => {
        this.busy.set(false);
        this.requisition.set(r.data);
        this.notify.success(r.description);
      },
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }
}
