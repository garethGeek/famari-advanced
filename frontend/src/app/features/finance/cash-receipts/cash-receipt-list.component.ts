import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { optionLabel } from '../models/finance-common.models';
import { CASH_RECEIPT_PAYMENT_METHODS, CASH_RECEIPT_STATUSES, CashReceipt, CashReceiptSummary } from '../models/cash-receipt.models';
import { CashReceiptService } from '../services/cash-receipt.service';

/** PHP view finance/cash-receipts/index (stat cards, filters, table). Route: /finance/cash-receipts */
@Component({
  selector: 'app-cash-receipt-list',
  imports: [
    DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent,
    StatCardComponent, StatusBadgeComponent,
  ],
  templateUrl: './cash-receipt-list.component.html',
})
export class CashReceiptListComponent implements OnInit {
  private readonly receipts = inject(CashReceiptService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<CashReceipt>((q) => this.receipts.list(q), { sortBy: 'receiptDate', direction: 'desc' });
  protected readonly summary = signal<CashReceiptSummary | null>(null);
  protected readonly methods = CASH_RECEIPT_PAYMENT_METHODS;
  protected readonly statuses = CASH_RECEIPT_STATUSES;
  protected readonly methodLabel = (v: string) => optionLabel(CASH_RECEIPT_PAYMENT_METHODS, v);

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected async remove(receipt: CashReceipt): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete cash receipt',
      message: `Are you sure you want to delete receipt ${receipt.receiptNumber} from ${receipt.receivedFrom}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.receipts.delete(receipt.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.receipts.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
