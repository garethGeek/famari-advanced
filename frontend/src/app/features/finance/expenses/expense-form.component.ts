import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { EXPENSE_CATEGORIES, EXPENSE_PAYMENT_METHODS, Expense, ExpensePaymentMethod, ExpenseRequest } from '../models/expense.models';
import { ExpenseService } from '../services/expense.service';
import { blankToNull, numberOrNull, todayIso, withCurrent } from '../utils/finance-form.utils';

/** PHP views finance/expenses/create and edit. Routes: /finance/expenses/new, /finance/expenses/:id/edit */
@Component({
  selector: 'app-expense-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './expense-form.component.html',
})
export class ExpenseFormComponent implements OnInit {
  private readonly expenses = inject(ExpenseService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly categories = EXPENSE_CATEGORIES;
  protected readonly methods = EXPENSE_PAYMENT_METHODS;
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly isEdit = computed(() => !!this.id());

  protected readonly form = this.fb.group({
    category: ['', [Validators.required, Validators.maxLength(255)]],
    expenseDate: [todayIso(), Validators.required],
    description: ['', Validators.required],
    amount: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    vehicleId: this.fb.control<number | null>(null),
    vendor: ['', Validators.maxLength(255)],
    receiptNumber: ['', Validators.maxLength(255)],
    paymentMethod: this.fb.control<ExpensePaymentMethod | null>(null),
  });

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      this.loadVehicles(null);
      return;
    }
    this.loading.set(true);
    this.expenses.get(id).subscribe({
      next: (e) => {
        this.patch(e);
        this.loadVehicles(e);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the expense.');
        this.router.navigate(['/finance/expenses']);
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
    const body: ExpenseRequest = {
      category: v.category,
      description: v.description.trim(),
      amount: numberOrNull(v.amount),
      expenseDate: v.expenseDate,
      vehicleId: v.vehicleId,
      receiptNumber: blankToNull(v.receiptNumber),
      vendor: blankToNull(v.vendor),
      paymentMethod: v.paymentMethod,
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.expenses.update(id, body) : this.expenses.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/finance/expenses', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private loadVehicles(current: Expense | null): void {
    this.lookups.vehicles().subscribe({
      next: (v) => this.vehicles.set(withCurrent(v, current?.vehicleId, current?.vehicleLabel)),
      error: (e) => this.notify.httpError(e),
    });
  }

  private patch(e: Expense): void {
    this.form.patchValue({
      category: e.category,
      expenseDate: e.expenseDate,
      description: e.description,
      amount: e.amount,
      vehicleId: e.vehicleId,
      vendor: e.vendor ?? '',
      receiptNumber: e.receiptNumber ?? '',
      paymentMethod: e.paymentMethod,
    });
  }
}
