import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { optionLabel } from '../models/finance-common.models';
import { CASH_RECEIPT_PAYMENT_METHODS, CashReceipt } from '../models/cash-receipt.models';
import { CashReceiptService } from '../services/cash-receipt.service';
import { RECEIPT_ISSUER } from '../utils/company-info';

/** PHP view finance/cash-receipts/show (printable receipt with edit, print, delete). Route: /finance/cash-receipts/:id */
@Component({
  selector: 'app-cash-receipt-detail',
  imports: [DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, LoadingComponent, StatusBadgeComponent],
  templateUrl: './cash-receipt-detail.component.html',
  styles: `
    .receipt-sheet { max-width: 720px; margin: 0 auto; }
    .receipt-amount { font-size: 1.75rem; font-weight: 700; }
    @media print {
      .receipt-sheet { max-width: none; border: 0 !important; }
      .receipt-sheet .card-body { padding: 0 !important; }
    }
  `,
})
export class CashReceiptDetailComponent implements OnInit {
  private readonly receipts = inject(CashReceiptService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly receipt = signal<CashReceipt | null>(null);
  protected readonly loading = signal(true);
  protected readonly issuer = RECEIPT_ISSUER;
  protected readonly printedAt = new Date();
  protected readonly methodLabel = (v: string) => optionLabel(CASH_RECEIPT_PAYMENT_METHODS, v);

  ngOnInit(): void {
    this.receipts.get(this.id()).subscribe({
      next: (r) => {
        this.receipt.set(r);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the cash receipt.');
        this.router.navigate(['/finance/cash-receipts']);
      },
    });
  }

  protected print(): void {
    window.print();
  }

  protected async remove(): Promise<void> {
    const r = this.receipt();
    if (!r) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete cash receipt',
      message: `Are you sure you want to delete receipt ${r.receiptNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.receipts.delete(r.id).subscribe({
      next: (res) => {
        this.notify.success(res.description);
        this.router.navigate(['/finance/cash-receipts']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
