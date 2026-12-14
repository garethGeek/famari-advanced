import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import {
  MONTHS, PAYROLL_STATUSES, PAYROLL_TYPES, PayrollRunDetail, PayrollRunSummary, PayrollStats, optionLabel,
} from '../models/hr.models';
import { PayrollService } from '../services/payroll.service';
import { departmentLabel } from '../utils/departments';

/** PHP view hr/payroll (cards, month/year/status filters, runs table) plus a run detail dialog. Route: /hr/payroll */
@Component({
  selector: 'app-payroll-list',
  imports: [
    DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent,
    StatCardComponent, StatusBadgeComponent, ModalComponent,
  ],
  templateUrl: './payroll-list.component.html',
})
export class PayrollListComponent implements OnInit {
  private readonly payroll = inject(PayrollService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<PayrollRunSummary>((q) => this.payroll.list(q));
  protected readonly stats = signal<PayrollStats | null>(null);
  protected readonly detail = signal<PayrollRunDetail | null>(null);
  protected readonly detailOpen = signal(false);
  protected readonly detailLoading = signal(false);
  protected readonly busy = signal(false);

  protected readonly months = MONTHS;
  protected readonly statuses = PAYROLL_STATUSES;
  protected readonly years = Array.from({ length: 6 }, (_, i) => new Date().getFullYear() - i);
  protected readonly typeLabel = (t: string) => optionLabel(PAYROLL_TYPES, t);
  protected readonly departmentLabel = departmentLabel;

  ngOnInit(): void {
    this.list.load();
    this.loadStats();
  }

  protected view(run: PayrollRunSummary): void {
    this.detail.set(null);
    this.detailOpen.set(true);
    this.detailLoading.set(true);
    this.payroll.get(run.payrollNumber).subscribe({
      next: (d) => {
        this.detail.set(d);
        this.detailLoading.set(false);
      },
      error: (err) => {
        this.detailLoading.set(false);
        this.detailOpen.set(false);
        this.notify.httpError(err, 'Could not load the payroll run.');
      },
    });
  }

  protected async process(run: PayrollRunSummary): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Process payroll',
      message: `Process payroll ${run.payrollNumber} for ${run.employeeCount} employee(s), net pay ${this.money(run.totalNet)}? Payslips are generated and the run can no longer be changed.`,
      variant: 'success',
      confirmText: 'Process Payroll',
    });
    if (ok) {
      this.runAction(this.payroll.process(run.payrollNumber));
    }
  }

  protected async cancel(run: PayrollRunSummary): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Cancel payroll',
      message: `Cancel payroll ${run.payrollNumber}? Its employees can then be paid in a new run for the same period.`,
      variant: 'warning',
      confirmText: 'Cancel Payroll',
      cancelText: 'Keep',
    });
    if (ok) {
      this.runAction(this.payroll.cancel(run.payrollNumber));
    }
  }

  protected async remove(run: PayrollRunSummary): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete payroll',
      message: `Delete payroll ${run.payrollNumber} and its ${run.employeeCount} employee line(s)? This action cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.busy.set(true);
    this.payroll.delete(run.payrollNumber).subscribe({
      next: (r) => {
        this.busy.set(false);
        this.notify.success(r.description);
        this.detailOpen.set(false);
        this.refresh();
      },
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }

  private runAction(action: ReturnType<PayrollService['process']>): void {
    this.busy.set(true);
    action.subscribe({
      next: (r) => {
        this.busy.set(false);
        this.notify.success(r.description);
        if (this.detailOpen()) {
          this.detail.set(r.data);
        }
        this.refresh();
      },
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }

  private refresh(): void {
    this.list.load();
    this.loadStats();
  }

  private loadStats(): void {
    this.payroll.stats().subscribe({ next: (s) => this.stats.set(s), error: (e) => this.notify.httpError(e) });
  }

  private money(value: number): string {
    return `TZS ${Number(value ?? 0).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  }
}
