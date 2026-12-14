import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PaymentFormComponent } from '../components/payment-form.component';
import { RelatedRecordsCardComponent } from '../components/related-records-card.component';
import { PaymentRequest, REVENUE_PAYMENT_METHODS, optionLabel } from '../models/finance-common.models';
import { REVENUE_CATEGORIES, Revenue } from '../models/revenue.models';
import { RevenueService } from '../services/revenue.service';

/** PHP view finance/revenue/show (info, financial summary, record-payment card). Route: /finance/revenue/:id */
@Component({
  selector: 'app-revenue-detail',
  imports: [DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, LoadingComponent, StatusBadgeComponent, PaymentFormComponent, RelatedRecordsCardComponent],
  templateUrl: './revenue-detail.component.html',
})
export class RevenueDetailComponent implements OnInit {
  private readonly revenues = inject(RevenueService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly revenue = signal<Revenue | null>(null);
  protected readonly loading = signal(true);
  protected readonly paying = signal(false);
  protected readonly paymentErrors = signal<Record<string, string>>({});
  protected readonly paymentMethods = REVENUE_PAYMENT_METHODS;
  protected readonly categoryLabel = (v: string) => optionLabel(REVENUE_CATEGORIES, v);
  protected readonly methodLabel = (v: string | null) => optionLabel(REVENUE_PAYMENT_METHODS, v);

  ngOnInit(): void {
    this.revenues.get(this.id()).subscribe({
      next: (r) => {
        this.revenue.set(r);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the revenue record.');
        this.router.navigate(['/finance/revenue']);
      },
    });
  }

  protected recordPayment(body: PaymentRequest): void {
    const r = this.revenue();
    if (!r) {
      return;
    }
    this.paying.set(true);
    this.paymentErrors.set({});
    this.revenues.recordPayment(r.id, body).subscribe({
      next: (res) => {
        this.paying.set(false);
        this.revenue.set(res.data);
        this.notify.success(res.description);
      },
      error: (err) => {
        this.paying.set(false);
        this.paymentErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(): Promise<void> {
    const r = this.revenue();
    if (!r) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete revenue record',
      message: `Are you sure you want to delete revenue ${r.revenueNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.revenues.delete(r.id).subscribe({
      next: (res) => {
        this.notify.success(res.description);
        this.router.navigate(['/finance/revenue']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
