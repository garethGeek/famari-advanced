import { Component, ElementRef, OnInit, inject, signal, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { PayableSummary, SUPPLIER_PAYMENT_METHODS, SupplierBill } from '../models/accounting.models';
import { PayableService } from '../services/payable.service';

const todayIso = (): string => {
  const d = new Date();
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
};

/**
 * PHP view accounting/accounts-payable/index: summary cards, outstanding bills, the "Quick Payment Entry"
 * form and the payment summary. Route: /accounting/payables
 */
@Component({
  selector: 'app-payables',
  imports: [
    DatePipe, ReactiveFormsModule, MoneyPipe, PageHeaderComponent, StatCardComponent, StatusBadgeComponent, PaginationComponent,
    LoadingComponent, EmptyStateComponent, FieldErrorComponent,
  ],
  templateUrl: './payables.component.html',
})
export class PayablesComponent implements OnInit {
  private readonly payables = inject(PayableService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly paymentCard = viewChild<ElementRef<HTMLElement>>('paymentCard');

  protected readonly list = new PagedList<SupplierBill>((q) => this.payables.bills(q), {
    outstandingOnly: true, sortBy: 'dueDate', direction: 'asc', size: 20,
  });
  protected readonly summary = signal<PayableSummary | null>(null);
  protected readonly openBills = signal<SupplierBill[]>([]);
  protected readonly bankAccounts = signal<Lookup[]>([]);
  protected readonly methods = SUPPLIER_PAYMENT_METHODS;
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly paymentForm = this.fb.group({
    supplierBillId: this.fb.control<number | null>(null, Validators.required),
    amount: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.01)]),
    paymentDate: [todayIso(), Validators.required],
    paymentMethod: ['BANK_TRANSFER', Validators.required],
    bankAccountId: this.fb.control<number | null>(null),
    referenceNumber: ['', Validators.maxLength(255)],
  });

  ngOnInit(): void {
    this.list.load();
    this.refreshSide();
    this.lookups.bankAccounts().subscribe({ next: (b) => this.bankAccounts.set(b), error: (e) => this.notify.httpError(e) });
  }

  protected statusColor(status: string): string {
    switch (status) {
      case 'PAID': return 'success';
      case 'PARTIAL': return 'info';
      case 'OVERDUE': return 'danger';
      case 'DRAFT': return 'secondary';
      default: return 'warning';
    }
  }

  /** "Record Payment" on a row fills the quick payment form (as the PHP bill select did). */
  protected payBill(bill: SupplierBill): void {
    this.paymentForm.patchValue({ supplierBillId: bill.id, amount: bill.outstandingAmount });
    this.paymentCard()?.nativeElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  /** Selecting a bill proposes its outstanding amount. */
  protected onBillChange(): void {
    const bill = this.openBills().find((b) => b.id === this.paymentForm.controls.supplierBillId.value);
    if (bill) {
      this.paymentForm.controls.amount.setValue(bill.outstandingAmount);
    }
  }

  protected async recordPayment(): Promise<void> {
    this.tick.update((n) => n + 1);
    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }
    const v = this.paymentForm.getRawValue();
    const bill = this.openBills().find((b) => b.id === v.supplierBillId);
    const amount = Number(v.amount);
    if (bill && amount > bill.outstandingAmount) {
      this.notify.warning('The payment is more than the outstanding amount of the bill.');
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Record payment',
      message: `Record a payment of ${amount.toFixed(2)} for bill ${bill?.billNumber ?? ''}?`,
      confirmText: 'Record Payment',
      variant: 'primary',
    });
    if (!ok) {
      return;
    }
    this.saving.set(true);
    this.serverErrors.set({});
    this.payables.recordPayment({
      supplierBillId: Number(v.supplierBillId),
      amount,
      paymentDate: v.paymentDate,
      paymentMethod: v.paymentMethod,
      bankAccountId: v.bankAccountId ? Number(v.bankAccountId) : null,
      referenceNumber: v.referenceNumber.trim() || null,
      notes: null,
    }).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.paymentForm.reset({ supplierBillId: null, amount: null, paymentDate: todayIso(), paymentMethod: 'BANK_TRANSFER', bankAccountId: null, referenceNumber: '' });
        this.tick.set(0);
        this.list.load();
        this.refreshSide();
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private refreshSide(): void {
    this.payables.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
    this.payables.bills({ outstandingOnly: true, sortBy: 'dueDate', direction: 'asc', size: 200 }).subscribe({
      next: (r) => this.openBills.set(r.data ?? []),
      error: (e) => this.notify.httpError(e),
    });
  }
}
