import { DestroyRef, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { Invoice } from '../models/invoice.models';
import { FinanceInvoiceService } from '../services/finance-invoice.service';

/**
 * Loads the invoice of a print view and optionally opens the print dialog
 * (the PHP "PDF" action returned the print view: the browser's "Save as PDF" replaces it).
 * Create it in a component field initializer (it uses inject()).
 */
export class InvoicePrintLoader {
  private readonly invoices = inject(FinanceInvoiceService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private timer?: ReturnType<typeof setTimeout>;

  readonly invoice = signal<Invoice | null>(null);
  readonly loading = signal(true);
  readonly printedAt = new Date();

  constructor() {
    inject(DestroyRef).onDestroy(() => clearTimeout(this.timer));
  }

  load(id: string, autoPrint: boolean): void {
    this.invoices.get(id).subscribe({
      next: (inv) => {
        this.invoice.set(inv);
        this.loading.set(false);
        if (autoPrint) {
          this.timer = setTimeout(() => window.print(), 300);
        }
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the invoice.');
        this.router.navigate(['/finance/invoices']);
      },
    });
  }

  print(): void {
    window.print();
  }
}
