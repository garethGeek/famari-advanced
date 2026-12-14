import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import {
  CASH_RECEIPT_PAYMENT_METHODS, CASH_RECEIPT_STATUSES, CashReceipt, CashReceiptPaymentMethod, CashReceiptRequest,
  CashReceiptStatus, needsBankAccount,
} from '../models/cash-receipt.models';
import { CashReceiptService } from '../services/cash-receipt.service';
import { blankToNull, numberOrNull, todayIso, withCurrent } from '../utils/finance-form.utils';

/** PHP views finance/cash-receipts/create and edit (bank account only for bank transfer / mobile money). */
@Component({
  selector: 'app-cash-receipt-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './cash-receipt-form.component.html',
})
export class CashReceiptFormComponent implements OnInit {
  private readonly receipts = inject(CashReceiptService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly methods = CASH_RECEIPT_PAYMENT_METHODS;
  protected readonly statuses = CASH_RECEIPT_STATUSES;
  protected readonly bankAccounts = signal<Lookup[]>([]);
  protected readonly receipt = signal<CashReceipt | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly isEdit = computed(() => !!this.id());

  protected readonly form = this.fb.group({
    receiptDate: [todayIso(), Validators.required],
    receivedFrom: ['', [Validators.required, Validators.maxLength(255)]],
    amount: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.01)]),
    paymentMethod: this.fb.control<CashReceiptPaymentMethod | ''>('', Validators.required),
    bankAccountId: this.fb.control<number | null>(null),
    referenceNumber: ['', Validators.maxLength(255)],
    status: this.fb.control<CashReceiptStatus>('PENDING', Validators.required),
    description: [''],
  });

  private readonly method = toSignal(this.form.controls.paymentMethod.valueChanges, { initialValue: this.form.controls.paymentMethod.value });
  protected readonly showBankAccount = computed(() => needsBankAccount(this.method()));

  constructor() {
    // PHP script: show + require the bank account for bank transfer / mobile money, otherwise hide and clear it.
    this.form.controls.paymentMethod.valueChanges.pipe(takeUntilDestroyed()).subscribe((m) => {
      const bank = this.form.controls.bankAccountId;
      if (needsBankAccount(m)) {
        bank.setValidators(Validators.required);
      } else {
        bank.clearValidators();
        bank.setValue(null);
      }
      bank.updateValueAndValidity();
    });
  }

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      this.loadBankAccounts(null);
      return;
    }
    this.loading.set(true);
    this.receipts.get(id).subscribe({
      next: (r) => {
        this.receipt.set(r);
        this.form.patchValue({
          receiptDate: r.receiptDate,
          receivedFrom: r.receivedFrom,
          amount: r.amount,
          paymentMethod: r.paymentMethod,
          referenceNumber: r.referenceNumber ?? '',
          status: r.status,
          description: r.description ?? '',
        });
        this.form.controls.bankAccountId.setValue(r.bankAccountId);
        this.loadBankAccounts(r);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the cash receipt.');
        this.router.navigate(['/finance/cash-receipts']);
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
    const body: CashReceiptRequest = {
      receiptDate: v.receiptDate,
      receivedFrom: v.receivedFrom.trim(),
      amount: numberOrNull(v.amount),
      paymentMethod: v.paymentMethod,
      bankAccountId: needsBankAccount(v.paymentMethod) ? v.bankAccountId : null,
      referenceNumber: blankToNull(v.referenceNumber),
      status: v.status,
      description: blankToNull(v.description),
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.receipts.update(id, body) : this.receipts.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/finance/cash-receipts', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private loadBankAccounts(current: CashReceipt | null): void {
    this.lookups.bankAccounts().subscribe({
      next: (list) => this.bankAccounts.set(withCurrent(list, current?.bankAccountId, current?.bankAccountName)),
      error: (e) => this.notify.httpError(e),
    });
  }
}
