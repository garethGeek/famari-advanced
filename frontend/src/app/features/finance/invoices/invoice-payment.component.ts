import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PaymentFormComponent } from '../components/payment-form.component';
import { PaymentRequest } from '../models/finance-common.models';
import { INVOICE_PAYMENT_METHODS, Invoice, InvoicePaymentMethod, canPayInvoice } from '../models/invoice.models';
import { FinanceInvoiceService } from '../services/finance-invoice.service';

/** PHP view finance/invoices/payment (payment form + invoice summary). Route: /finance/invoices/:id/payment */
@Component({
  selector: 'app-invoice-payment',
  imports: [DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, LoadingComponent, StatusBadgeComponent, PaymentFormComponent],
  template: `
    <app-page-header title="Record Payment"
      [breadcrumbs]="[{ label: 'Finance' }, { label: 'Invoices', link: '/finance/invoices' }, { label: invoice()?.invoiceNumber ?? 'Invoice', link: ['/finance/invoices', id()] }, { label: 'Payment' }]">
      <a [routerLink]="['/finance/invoices', id()]" class="btn btn-light border"><i class="bi bi-arrow-left me-1"></i>Back to Invoice</a>
    </app-page-header>

    @if (loading()) {
      <app-loading />
    } @else if (invoice(); as inv) {
      <div class="row g-3">
        <div class="col-lg-7">
          <div class="card">
            <div class="card-header fw-semibold"><i class="bi bi-cash-coin me-1"></i>Payment Details</div>
            <div class="card-body">
              @if (canPay(inv)) {
                <app-finance-payment-form [amountDue]="inv.amountDue" [currency]="inv.currency" [methods]="paymentMethods"
                  [saving]="saving()" [serverErrors]="serverErrors()" (submitted)="save($event)" />
              } @else {
                <div class="alert alert-success mb-0"><i class="bi bi-check-circle me-1"></i>No payment can be recorded: this invoice is {{ inv.status.toLowerCase() }}.</div>
              }
            </div>
          </div>
        </div>
        <div class="col-lg-5">
          <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
              <span class="fw-semibold">Invoice Summary</span>
              <app-status-badge [status]="inv.status" />
            </div>
            <ul class="list-group list-group-flush small">
              <li class="list-group-item d-flex justify-content-between"><span>Invoice #</span><span class="fw-semibold">{{ inv.invoiceNumber }}</span></li>
              <li class="list-group-item d-flex justify-content-between"><span>Customer</span><span>{{ inv.customerName ?? 'N/A' }}</span></li>
              <li class="list-group-item d-flex justify-content-between"><span>Invoice Date</span><span>{{ inv.invoiceDate | date: 'mediumDate' }}</span></li>
              <li class="list-group-item d-flex justify-content-between"><span>Due Date</span><span [class.text-danger]="inv.overdue">{{ inv.dueDate | date: 'mediumDate' }}</span></li>
              <li class="list-group-item d-flex justify-content-between"><span>Total Amount</span><span>{{ inv.totalAmount | money: inv.currency }}</span></li>
              <li class="list-group-item d-flex justify-content-between text-success"><span>Amount Paid</span><span>{{ inv.amountPaid | money: inv.currency }}</span></li>
              <li class="list-group-item d-flex justify-content-between fw-bold"><span>Amount Due</span><span>{{ inv.amountDue | money: inv.currency }}</span></li>
            </ul>
          </div>
        </div>
      </div>
    }
  `,
})
export class InvoicePaymentComponent implements OnInit {
  private readonly invoices = inject(FinanceInvoiceService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly invoice = signal<Invoice | null>(null);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly paymentMethods = INVOICE_PAYMENT_METHODS;
  protected readonly canPay = canPayInvoice;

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

  protected save(body: PaymentRequest): void {
    const inv = this.invoice();
    if (!inv) {
      return;
    }
    this.saving.set(true);
    this.serverErrors.set({});
    this.invoices.recordPayment(inv.id, { ...body, paymentMethod: body.paymentMethod as InvoicePaymentMethod }).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/finance/invoices', inv.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
