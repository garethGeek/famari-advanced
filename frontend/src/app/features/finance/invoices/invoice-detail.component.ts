import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PaymentFormComponent } from '../components/payment-form.component';
import { RelatedRecordsCardComponent } from '../components/related-records-card.component';
import { PaymentRequest, optionLabel } from '../models/finance-common.models';
import { INVOICE_PAYMENT_METHODS, Invoice, InvoicePaymentMethod, PAYMENT_TERMS, canPayInvoice } from '../models/invoice.models';
import { FinanceInvoiceService } from '../services/finance-invoice.service';

/** PHP view finance/invoices/show (lines, totals, payment modal, payment history, print menu). Route: /finance/invoices/:id */
@Component({
  selector: 'app-invoice-detail',
  imports: [
    DatePipe, DecimalPipe, RouterLink, HumanizePipe, MoneyPipe, PageHeaderComponent, LoadingComponent, ModalComponent,
    StatusBadgeComponent, PaymentFormComponent, RelatedRecordsCardComponent,
  ],
  templateUrl: './invoice-detail.component.html',
})
export class InvoiceDetailComponent implements OnInit {
  private readonly invoices = inject(FinanceInvoiceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly invoice = signal<Invoice | null>(null);
  protected readonly loading = signal(true);
  protected readonly showPayment = signal(false);
  protected readonly showPrintMenu = signal(false);
  protected readonly saving = signal(false);
  protected readonly paymentErrors = signal<Record<string, string>>({});
  protected readonly paymentMethods = INVOICE_PAYMENT_METHODS;
  protected readonly canPay = computed(() => canPayInvoice(this.invoice()));
  protected readonly termsLabel = (v: string | null) => optionLabel(PAYMENT_TERMS, v);
  protected readonly methodLabel = (v: string | null) => optionLabel(INVOICE_PAYMENT_METHODS, v);

  ngOnInit(): void {
    this.invoices.get(this.id()).subscribe({
      next: (inv) => {
        this.invoice.set(inv);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the invoice.');
        this.router.navigate(['/finance/invoices']);
      },
    });
  }

  protected openPayment(): void {
    this.paymentErrors.set({});
    this.showPayment.set(true);
  }

  protected recordPayment(body: PaymentRequest): void {
    const inv = this.invoice();
    if (!inv) {
      return;
    }
    this.saving.set(true);
    this.paymentErrors.set({});
    this.invoices.recordPayment(inv.id, { ...body, paymentMethod: body.paymentMethod as InvoicePaymentMethod }).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.showPayment.set(false);
        this.invoice.set(r.data);
        this.notify.success(r.description);
      },
      error: (err) => {
        this.saving.set(false);
        this.paymentErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(): Promise<void> {
    const inv = this.invoice();
    if (!inv) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete invoice',
      message: `Are you sure you want to delete invoice ${inv.invoiceNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.invoices.delete(inv.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/finance/invoices']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
