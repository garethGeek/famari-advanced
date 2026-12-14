import { Component, OnInit, input } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { COMPANY_INFO } from '../utils/company-info';
import { InvoicePrintLoader } from './invoice-print-loader';

/** PHP view finance/invoices/print-compact (one-page compact layout). Route: /finance/invoices/:id/print-compact */
@Component({
  selector: 'app-invoice-print-compact',
  imports: [DatePipe, DecimalPipe, RouterLink, HumanizePipe, MoneyPipe, LoadingComponent],
  template: `
    <div class="no-print d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
      <a [routerLink]="['/finance/invoices', id()]" class="btn btn-light border"><i class="bi bi-arrow-left me-1"></i>Back to Invoice</a>
      <div class="d-flex gap-2">
        <a [routerLink]="['/finance/invoices', id(), 'print']" class="btn btn-outline-secondary"><i class="bi bi-file-earmark-text me-1"></i>Full</a>
        <button type="button" class="btn btn-success" (click)="loader.print()" [disabled]="!loader.invoice()"><i class="bi bi-printer me-1"></i>Print</button>
      </div>
    </div>

    @if (loader.loading()) {
      <app-loading />
    } @else if (loader.invoice(); as inv) {
      <div class="card compact-sheet mx-auto small" style="max-width: 720px">
        <div class="card-body">
          <div class="d-flex justify-content-between align-items-baseline border-bottom pb-2 mb-2">
            <strong class="fs-6">{{ company.name }}</strong>
            <span class="text-muted">{{ company.phone }} · {{ company.email }}</span>
          </div>
          <div class="d-flex flex-wrap justify-content-between gap-2 mb-2">
            <span><strong>INVOICE #{{ inv.invoiceNumber }}</strong></span>
            <span>Date: {{ inv.invoiceDate | date: 'MMM d, y' }}</span>
            <span>Due: {{ inv.dueDate | date: 'MMM d, y' }}</span>
            <span>Status: {{ inv.status | humanize }}</span>
          </div>
          <div class="mb-2">
            <strong>Customer:</strong> {{ inv.customer?.name ?? 'N/A' }}{{ inv.customer?.phone ? ' · ' + inv.customer?.phone : '' }}
            @if (inv.trip) { <span class="ms-2"><strong>Trip:</strong> {{ inv.trip.label }}</span> }
            @if (inv.order) { <span class="ms-2"><strong>Order:</strong> #{{ inv.order.orderNumber }}</span> }
          </div>
          <table class="table table-sm table-bordered mb-2">
            <thead class="table-light"><tr><th>Item</th><th class="text-center">Qty</th><th class="text-end">Price</th><th class="text-end">Total</th></tr></thead>
            <tbody>
              @for (l of inv.lineItems ?? []; track l.id) {
                <tr>
                  <td>{{ l.description }}</td>
                  <td class="text-center">{{ l.quantity | number: '1.0-2' }}</td>
                  <td class="text-end text-nowrap">{{ l.unitPrice | money: '' }}</td>
                  <td class="text-end text-nowrap">{{ l.totalAmount | money: '' }}</td>
                </tr>
              } @empty {
                <tr><td colspan="4" class="text-center text-muted">No items.</td></tr>
              }
            </tbody>
          </table>
          <div class="ms-auto" style="max-width: 280px">
            <div class="d-flex justify-content-between"><span>Subtotal</span><span>{{ inv.subtotal | money: inv.currency }}</span></div>
            @if (inv.taxAmount > 0) { <div class="d-flex justify-content-between"><span>Tax</span><span>{{ inv.taxAmount | money: inv.currency }}</span></div> }
            @if (inv.discountAmount > 0) { <div class="d-flex justify-content-between"><span>Discount</span><span>−{{ inv.discountAmount | money: inv.currency }}</span></div> }
            <div class="d-flex justify-content-between fw-bold border-top pt-1"><span>Total</span><span>{{ inv.totalAmount | money: inv.currency }}</span></div>
            @if (inv.amountPaid > 0) {
              <div class="d-flex justify-content-between"><span>Paid</span><span>{{ inv.amountPaid | money: inv.currency }}</span></div>
              <div class="d-flex justify-content-between fw-semibold"><span>Due</span><span>{{ inv.amountDue | money: inv.currency }}</span></div>
            }
          </div>
          <div class="text-center text-muted mt-3">Thank you for your business!</div>
        </div>
      </div>
    }
  `,
  styles: `
    @media print {
      .compact-sheet { border: 0 !important; max-width: none !important; }
      .compact-sheet .card-body { padding: 0 !important; }
    }
  `,
})
export class InvoicePrintCompactComponent implements OnInit {
  readonly id = input.required<string>();

  protected readonly loader = new InvoicePrintLoader();
  protected readonly company = COMPANY_INFO;

  ngOnInit(): void {
    this.loader.load(this.id(), false);
  }
}
