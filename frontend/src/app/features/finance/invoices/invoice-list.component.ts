import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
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
import { PaymentRequest } from '../models/finance-common.models';
import { INVOICE_PAYMENT_METHODS, INVOICE_STATUSES, Invoice, InvoicePaymentMethod, InvoiceSummary, canPayInvoice } from '../models/invoice.models';
import { FinanceInvoiceService } from '../services/finance-invoice.service';

/** PHP view finance/invoices/index (stat cards, table with print links, record-payment modal). Route: /finance/invoices */
@Component({
  selector: 'app-invoice-list',
  imports: [
    DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent,
    StatCardComponent, StatusBadgeComponent, ModalComponent, PaymentFormComponent,
  ],
  templateUrl: './invoice-list.component.html',
})
export class InvoiceListComponent implements OnInit {
  private readonly invoices = inject(FinanceInvoiceService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Invoice>((q) => this.invoices.list(q), { sortBy: 'invoiceDate', direction: 'desc' });
  protected readonly summary = signal<InvoiceSummary | null>(null);
  protected readonly customers = signal<Lookup[]>([]);
  protected readonly statuses = INVOICE_STATUSES;
  protected readonly paymentMethods = INVOICE_PAYMENT_METHODS;
  protected readonly canPay = canPayInvoice;

  protected readonly paying = signal<Invoice | null>(null);
  protected readonly saving = signal(false);
  protected readonly paymentErrors = signal<Record<string, string>>({});

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
    this.lookups.customers().subscribe({ next: (c) => this.customers.set(c), error: (e) => this.notify.httpError(e) });
  }

  protected openPayment(invoice: Invoice): void {
    this.paymentErrors.set({});
    this.paying.set(invoice);
  }

  protected recordPayment(body: PaymentRequest): void {
    const invoice = this.paying();
    if (!invoice) {
      return;
    }
    this.saving.set(true);
    this.paymentErrors.set({});
    this.invoices.recordPayment(invoice.id, { ...body, paymentMethod: body.paymentMethod as InvoicePaymentMethod }).subscribe({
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

  protected async remove(invoice: Invoice): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete invoice',
      message: `Are you sure you want to delete invoice ${invoice.invoiceNumber}? Its line items are deleted too. Invoices with payments cannot be deleted.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.invoices.delete(invoice.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.invoices.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
