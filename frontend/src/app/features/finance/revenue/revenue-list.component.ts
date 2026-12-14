import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, SlicePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { PaymentFormComponent } from '../components/payment-form.component';
import { PaymentRequest, REVENUE_PAYMENT_METHODS, optionLabel } from '../models/finance-common.models';
import { REVENUE_CATEGORIES, REVENUE_STATUSES, Revenue, RevenueSummary } from '../models/revenue.models';
import { RevenueService } from '../services/revenue.service';

/** PHP view finance/revenue/index (stat cards, table, record-payment modal). Route: /finance/revenue */
@Component({
  selector: 'app-revenue-list',
  imports: [
    DatePipe, SlicePipe, RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent,
    EmptyStateComponent, StatCardComponent, StatusBadgeComponent, ModalComponent, PaymentFormComponent,
  ],
  templateUrl: './revenue-list.component.html',
})
export class RevenueListComponent implements OnInit {
  private readonly revenues = inject(RevenueService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Revenue>((q) => this.revenues.list(q), { sortBy: 'revenueDate', direction: 'desc' });
  protected readonly summary = signal<RevenueSummary | null>(null);
  protected readonly categories = REVENUE_CATEGORIES;
  protected readonly statuses = REVENUE_STATUSES;
  protected readonly paymentMethods = REVENUE_PAYMENT_METHODS;
  protected readonly categoryLabel = (v: string) => optionLabel(REVENUE_CATEGORIES, v);

  protected readonly paying = signal<Revenue | null>(null);
  protected readonly saving = signal(false);
  protected readonly paymentErrors = signal<Record<string, string>>({});

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected openPayment(revenue: Revenue): void {
    this.paymentErrors.set({});
    this.paying.set(revenue);
  }

  protected recordPayment(body: PaymentRequest): void {
    const revenue = this.paying();
    if (!revenue) {
      return;
    }
    this.saving.set(true);
    this.paymentErrors.set({});
    this.revenues.recordPayment(revenue.id, body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.paying.set(null);
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => {
        this.saving.set(false);
        this.paymentErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(revenue: Revenue): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete revenue record',
      message: `Are you sure you want to delete revenue ${revenue.revenueNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.revenues.delete(revenue.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.revenues.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
