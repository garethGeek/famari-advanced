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
import { CURRENCIES, INCOME_PAYMENT_METHODS } from '../models/finance-common.models';
import {
  INCOME_CATEGORIES, INCOME_FREQUENCIES, INCOME_TYPES, Income, IncomeCategory, IncomeFrequency, IncomeRequest, IncomeType,
} from '../models/income.models';
import { IncomeService } from '../services/income.service';
import { blankToNull, num, numberOrNull, round2, todayIso } from '../utils/finance-form.utils';
import { RelatedLookups } from '../utils/related-lookups';

/** PHP views finance/income/create and edit. Routes: /finance/income/new, /finance/income/:id/edit */
@Component({
  selector: 'app-income-form',
  imports: [ReactiveFormsModule, RouterLink, MoneyPipe, PageHeaderComponent, FieldErrorComponent, LoadingComponent, RelatedFieldsComponent],
  templateUrl: './income-form.component.html',
})
export class IncomeFormComponent implements OnInit {
  private readonly incomes = inject(IncomeService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  /** Route parameter (edit mode). */
  readonly id = input<string>();

  protected readonly related = new RelatedLookups();
  protected readonly categories = INCOME_CATEGORIES;
  protected readonly types = INCOME_TYPES;
  protected readonly frequencies = INCOME_FREQUENCIES;
  protected readonly currencies = CURRENCIES;
  protected readonly paymentMethods = INCOME_PAYMENT_METHODS;

  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly income = signal<Income | null>(null);
  protected readonly isEdit = computed(() => !!this.id());

  protected readonly form = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(255)]],
    category: this.fb.control<IncomeCategory | ''>('', Validators.required),
    description: [''],
    customerId: this.fb.control<number | null>(null),
    tripId: this.fb.control<number | null>(null),
    orderId: this.fb.control<number | null>(null),
    incomeType: this.fb.control<IncomeType | ''>('ONE_TIME', Validators.required),
    frequency: this.fb.control<IncomeFrequency | null>('ONE_TIME'),
    isRecurring: [false],
    grossAmount: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.01)]),
    taxAmount: this.fb.control<number | null>(0, Validators.min(0)),
    discountAmount: this.fb.control<number | null>(0, Validators.min(0)),
    currency: ['TZS'],
    exchangeRate: this.fb.control<number | null>(1, Validators.min(0)),
    incomeDate: [todayIso(), Validators.required],
    dueDate: [''],
    invoiceNumber: ['', Validators.maxLength(100)],
    paymentMethod: [''],
    referenceNumber: ['', Validators.maxLength(100)],
    notes: [''],
  });

  private readonly values = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  /** net = gross - discount + tax (PHP form script and Income::calculateNetAmount). */
  protected readonly netAmount = computed(() => {
    const v = this.values();
    return round2(num(v.grossAmount) - num(v.discountAmount) + num(v.taxAmount));
  });
  protected readonly currency = computed(() => this.values().currency || 'TZS');
  protected readonly isRecurring = computed(() => !!this.values().isRecurring);

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      this.related.load();
      return;
    }
    this.loading.set(true);
    this.incomes.get(id).subscribe({
      next: (income) => {
        this.income.set(income);
        this.patch(income);
        this.related.load({ customerId: income.customerId, customerName: income.customerName, tripId: income.tripId, orderId: income.orderId });
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the income record.');
        this.router.navigate(['/finance/income']);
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
    const body: IncomeRequest = {
      title: v.title.trim(),
      description: blankToNull(v.description),
      customerId: v.customerId,
      tripId: v.tripId,
      orderId: v.orderId,
      category: v.category,
      incomeType: v.incomeType,
      grossAmount: numberOrNull(v.grossAmount),
      taxAmount: numberOrNull(v.taxAmount) ?? 0,
      discountAmount: numberOrNull(v.discountAmount) ?? 0,
      incomeDate: v.incomeDate,
      dueDate: blankToNull(v.dueDate),
      paymentMethod: blankToNull(v.paymentMethod),
      referenceNumber: blankToNull(v.referenceNumber),
      invoiceNumber: blankToNull(v.invoiceNumber),
      currency: v.currency,
      exchangeRate: numberOrNull(v.exchangeRate) ?? 1,
      frequency: v.frequency,
      isRecurring: v.isRecurring,
      notes: blankToNull(v.notes),
    };
    const id = this.id();
    const request = id ? this.incomes.update(id, body) : this.incomes.create(body);
    this.saving.set(true);
    this.serverErrors.set({});
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/finance/income', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private patch(i: Income): void {
    this.form.patchValue({
      title: i.title,
      category: i.category,
      description: i.description ?? '',
      customerId: i.customerId,
      tripId: i.tripId,
      orderId: i.orderId,
      incomeType: i.incomeType,
      frequency: i.frequency,
      isRecurring: !!i.isRecurring,
      grossAmount: i.grossAmount,
      taxAmount: i.taxAmount,
      discountAmount: i.discountAmount,
      currency: i.currency || 'TZS',
      exchangeRate: i.exchangeRate,
      incomeDate: i.incomeDate,
      dueDate: i.dueDate ?? '',
      invoiceNumber: i.invoiceNumber ?? '',
      paymentMethod: i.paymentMethod ?? '',
      referenceNumber: i.referenceNumber ?? '',
      notes: i.notes ?? '',
    });
  }
}
