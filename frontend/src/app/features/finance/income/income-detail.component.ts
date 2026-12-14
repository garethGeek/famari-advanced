import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PaymentFormComponent } from '../components/payment-form.component';
import { RelatedRecordsCardComponent } from '../components/related-records-card.component';
import { INCOME_PAYMENT_METHODS, PaymentRequest, optionLabel } from '../models/finance-common.models';
import { INCOME_CATEGORIES, INCOME_FREQUENCIES, Income } from '../models/income.models';
import { IncomeService } from '../services/income.service';

/** PHP view finance/income/show (details, record payment, recurring panel, delete). Route: /finance/income/:id */
@Component({
  selector: 'app-income-detail',
  imports: [
    DatePipe, RouterLink, HumanizePipe, MoneyPipe, PageHeaderComponent, LoadingComponent, StatusBadgeComponent,
    PaymentFormComponent, RelatedRecordsCardComponent,
  ],
  templateUrl: './income-detail.component.html',
})
export class IncomeDetailComponent implements OnInit {
  private readonly incomes = inject(IncomeService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly income = signal<Income | null>(null);
  protected readonly loading = signal(true);
  protected readonly paying = signal(false);
  protected readonly paymentErrors = signal<Record<string, string>>({});
  protected readonly working = signal(false);
  protected readonly paymentMethods = INCOME_PAYMENT_METHODS;

  protected readonly canPay = computed(() => {
    const i = this.income();
    return !!i && i.amountDue > 0 && i.paymentStatus !== 'RECEIVED' && i.paymentStatus !== 'CANCELLED';
  });
  protected readonly paidPercent = computed(() => {
    const i = this.income();
    return i && i.netAmount > 0 ? Math.min(100, Math.round((i.amountReceived / i.netAmount) * 100)) : 0;
  });

  protected readonly categoryLabel = (v: string) => optionLabel(INCOME_CATEGORIES, v);
  protected readonly frequencyLabel = (v: string | null) => optionLabel(INCOME_FREQUENCIES, v);
  protected readonly methodLabel = (v: string | null) => optionLabel(INCOME_PAYMENT_METHODS, v);

  ngOnInit(): void {
    this.incomes.get(this.id()).subscribe({
      next: (i) => {
        this.income.set(i);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the income record.');
        this.router.navigate(['/finance/income']);
      },
    });
  }

  protected recordPayment(body: PaymentRequest): void {
    const i = this.income();
    if (!i) {
      return;
    }
    this.paying.set(true);
    this.paymentErrors.set({});
    this.incomes.recordPayment(i.id, body).subscribe({
      next: (r) => {
        this.paying.set(false);
        this.income.set(r.data);
        this.notify.success(r.description);
      },
      error: (err) => {
        this.paying.set(false);
        this.paymentErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async createNextOccurrence(): Promise<void> {
    const i = this.income();
    if (!i) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Create next occurrence',
      message: `Create the next ${this.frequencyLabel(i.frequency).toLowerCase()} occurrence of ${i.incomeNumber}` +
        (i.nextOccurrence ? ` dated ${i.nextOccurrence}?` : '?'),
      confirmText: 'Create',
      variant: 'primary',
    });
    if (!ok) {
      return;
    }
    this.working.set(true);
    this.incomes.createNextOccurrence(i.id).subscribe({
      next: (r) => {
        this.working.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/finance/income', r.data.id]).then(() => this.reload(r.data.id));
      },
      error: (err) => {
        this.working.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(): Promise<void> {
    const i = this.income();
    if (!i) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete income record',
      message: `Are you sure you want to delete income ${i.incomeNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.incomes.delete(i.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/finance/income']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private reload(id: number): void {
    this.loading.set(true);
    this.incomes.get(id).subscribe({
      next: (i) => {
        this.income.set(i);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err);
      },
    });
  }
}
