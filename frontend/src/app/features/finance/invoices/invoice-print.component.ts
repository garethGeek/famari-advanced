import { Component, OnInit, input } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { optionLabel } from '../models/finance-common.models';
import { PAYMENT_TERMS } from '../models/invoice.models';
import { COMPANY_INFO } from '../utils/company-info';
import { InvoicePrintLoader } from './invoice-print-loader';

/** PHP views finance/invoices/print and the pdf action (same view). Route: /finance/invoices/:id/print[?pdf=1] */
@Component({
  selector: 'app-invoice-print',
  imports: [DatePipe, DecimalPipe, RouterLink, MoneyPipe, LoadingComponent, StatusBadgeComponent],
  templateUrl: './invoice-print.component.html',
  styleUrl: './invoice-print.component.css',
})
export class InvoicePrintComponent implements OnInit {
  readonly id = input.required<string>();
  /** Query parameter: open the print dialog at once ("Save as PDF"). */
  readonly pdf = input<string>();

  protected readonly loader = new InvoicePrintLoader();
  protected readonly company = COMPANY_INFO;
  protected readonly termsLabel = (v: string | null) => optionLabel(PAYMENT_TERMS, v);

  ngOnInit(): void {
    this.loader.load(this.id(), !!this.pdf());
  }
}
