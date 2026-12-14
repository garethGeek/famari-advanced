import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { CustomerInvoice, ReceivableSummary } from '../models/accounting.models';
import { ReceivableService } from '../services/receivable.service';

/** PHP view accounting/accounts-receivable/index (aging cards, outstanding invoices). Route: /accounting/receivables */
@Component({
  selector: 'app-receivables',
  imports: [DatePipe, MoneyPipe, PageHeaderComponent, StatCardComponent, StatusBadgeComponent, PaginationComponent, LoadingComponent, EmptyStateComponent],
  templateUrl: './receivables.component.html',
})
export class ReceivablesComponent implements OnInit {
  private readonly receivables = inject(ReceivableService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);

  protected readonly list = new PagedList<CustomerInvoice>((q) => this.receivables.invoices(q), {
    outstandingOnly: true, sortBy: 'dueDate', direction: 'asc', size: 25,
  });
  protected readonly summary = signal<ReceivableSummary | null>(null);
  protected readonly customers = signal<Lookup[]>([]);

  ngOnInit(): void {
    this.list.load();
    this.receivables.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
    this.lookups.customers().subscribe({ next: (c) => this.customers.set(c), error: (e) => this.notify.httpError(e) });
  }

  /** PHP row colours: over 60 days overdue red, over 30 yellow. */
  protected rowClass(i: CustomerInvoice): string {
    return i.daysOverdue > 60 ? 'table-danger' : i.daysOverdue > 30 ? 'table-warning' : '';
  }

  protected statusColor(status: string): string {
    return status === 'PAID' ? 'success' : status === 'OVERDUE' ? 'danger' : 'warning';
  }
}
