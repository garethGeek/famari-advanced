import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { RelatedFieldsComponent } from '../components/related-fields.component';
import { CURRENCIES, REVENUE_PAYMENT_METHODS } from '../models/finance-common.models';
import { REVENUE_CATEGORIES, REVENUE_STATUSES, Revenue, RevenueCategory, RevenueRequest, RevenueStatus } from '../models/revenue.models';
import { RevenueService } from '../services/revenue.service';
import { blankToNull, num, numberOrNull, round2, todayIso } from '../utils/finance-form.utils';
import { RelatedLookups } from '../utils/related-lookups';

/** PHP views finance/revenue/create and edit (edit adds payment status and amount received). */
@Component({
  selector: 'app-revenue-form',
  imports: [ReactiveFormsModule, RouterLink, MoneyPipe, PageHeaderComponent, FieldErrorComponent, LoadingComponent, RelatedFieldsComponent],
  templateUrl: './revenue-form.component.html',
})
export class RevenueFormComponent implements OnInit {
  private readonly revenues = inject(RevenueService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly related = new RelatedLookups();
  protected readonly categories = REVENUE_CATEGORIES;
  protected readonly statuses = REVENUE_STATUSES;
  protected readonly currencies = CURRENCIES;
  protected readonly paymentMethods = REVENUE_PAYMENT_METHODS;

  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly revenue = signal<Revenue | null>(null);
  protected readonly isEdit = computed(() => !!this.id());

  protected readonly form = this.fb.group({
    category: this.fb.control<RevenueCategory | ''>('', Validators.required),
    revenueDate: [todayIso(), Validators.required],
    description: ['', [Validators.required, Validators.maxLength(255)]],
    customerId: this.fb.control<number | null>(null),
    tripId: this.fb.control<number | null>(null),
    orderId: this.fb.control<number | null>(null),
    referenceNumber: ['', Validators.maxLength(100)],
    amount: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    taxAmount: this.fb.control<number | null>(0, Validators.min(0)),
    currency: ['TZS'],
    exchangeRate: this.fb.control<number | null>(1, Validators.min(0)),
    paymentMethod: [''],
    notes: [''],
    paymentStatus: this.fb.control<RevenueStatus | null>(null),
    amountReceived: this.fb.control<number | null>(null, Validators.min(0)),
  });

  private readonly values = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });
  /** total = amount + tax (PHP form script and Revenue::calculateTotal). */
  protected readonly total = computed(() => round2(num(this.values().amount) + num(this.values().taxAmount)));
  protected readonly currency = computed(() => this.values().currency || 'TZS');

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      this.related.load();
      return;
    }
    this.loading.set(true);
    this.revenues.get(id).subscribe({
      next: (r) => {
        this.revenue.set(r);
        this.patch(r);
        this.related.load({ customerId: r.customerId, customerName: r.customerName, tripId: r.tripId, orderId: r.orderId });
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the revenue record.');
        this.router.navigate(['/finance/revenue']);
      },
    });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fill in all required fields with valid values.');
      return;
    }
    const v = this.form.getRawValue();
    const body: RevenueRequest = {
      customerId: v.customerId,
      tripId: v.tripId,
      orderId: v.orderId,
      description: v.description.trim(),
      category: v.category,
      amount: numberOrNull(v.amount),
      taxAmount: numberOrNull(v.taxAmount) ?? 0,
      revenueDate: v.revenueDate,
      paymentMethod: blankToNull(v.paymentMethod),
      referenceNumber: blankToNull(v.referenceNumber),
      currency: v.currency,
      exchangeRate: numberOrNull(v.exchangeRate) ?? 1,
      notes: blankToNull(v.notes),
    };
    if (this.isEdit()) {
      body.paymentStatus = v.paymentStatus;
      body.amountReceived = numberOrNull(v.amountReceived);
    }
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.revenues.update(id, body) : this.revenues.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/finance/revenue', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private patch(r: Revenue): void {
    this.form.patchValue({
      category: r.category,
      revenueDate: r.revenueDate,
      description: r.description,
      customerId: r.customerId,
      tripId: r.tripId,
      orderId: r.orderId,
      referenceNumber: r.referenceNumber ?? '',
      amount: r.amount,
      taxAmount: r.taxAmount,
      currency: r.currency || 'TZS',
      exchangeRate: r.exchangeRate,
      paymentMethod: r.paymentMethod ?? '',
      notes: r.notes ?? '',
      paymentStatus: r.paymentStatus,
      amountReceived: r.amountReceived,
    });
  }
}
