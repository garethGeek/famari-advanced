import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormArray, FormControl, FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { RelatedFieldsComponent } from '../components/related-fields.component';
import { CURRENCIES } from '../models/finance-common.models';
import { Invoice, InvoiceLineItemRequest, InvoiceRequest, PAYMENT_TERMS } from '../models/invoice.models';
import { FinanceInvoiceService } from '../services/finance-invoice.service';
import { addDaysIso, blankToNull, num, numberOrNull, round2, todayIso } from '../utils/finance-form.utils';
import { RelatedLookups } from '../utils/related-lookups';

type LineItemGroup = FormGroup<{
  description: FormControl<string>;
  quantity: FormControl<number | null>;
  unitPrice: FormControl<number | null>;
}>;

/** Days added to the invoice date for the "net" payment terms. */
const TERM_DAYS: Record<string, number> = { net_15: 15, net_30: 30, net_60: 60 };

/** PHP views finance/invoices/create and edit (line items, tax, discount, totals). */
@Component({
  selector: 'app-invoice-form',
  imports: [ReactiveFormsModule, RouterLink, MoneyPipe, PageHeaderComponent, FieldErrorComponent, LoadingComponent, RelatedFieldsComponent],
  templateUrl: './invoice-form.component.html',
})
export class InvoiceFormComponent implements OnInit {
  private readonly invoices = inject(FinanceInvoiceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly related = new RelatedLookups();
  protected readonly terms = PAYMENT_TERMS;
  protected readonly currencies = CURRENCIES;
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly invoice = signal<Invoice | null>(null);
  protected readonly isEdit = computed(() => !!this.id());

  protected readonly lineItems: FormArray<LineItemGroup> = this.fb.array<LineItemGroup>([this.newLine()]);

  protected readonly form = this.fb.group({
    customerId: this.fb.control<number | null>(null, Validators.required),
    tripId: this.fb.control<number | null>(null),
    orderId: this.fb.control<number | null>(null),
    invoiceDate: [todayIso(), Validators.required],
    dueDate: [todayIso(30), Validators.required],
    paymentTerms: ['net_30'],
    taxAmount: this.fb.control<number | null>(0, Validators.min(0)),
    discountAmount: this.fb.control<number | null>(0, Validators.min(0)),
    currency: ['TZS'],
    exchangeRate: this.fb.control<number | null>(1, Validators.min(0)),
    notes: [''],
    lineItems: this.lineItems,
  });

  private readonly values = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  protected readonly lineTotals = computed(() =>
    (this.values().lineItems ?? []).map((l) => round2(num(l?.quantity) * num(l?.unitPrice))),
  );
  protected readonly subtotal = computed(() => round2(this.lineTotals().reduce((a, b) => a + b, 0)));
  /** total = subtotal + tax - discount (the server recalculates the same way). */
  protected readonly total = computed(() => round2(this.subtotal() + num(this.values().taxAmount) - num(this.values().discountAmount)));
  protected readonly currency = computed(() => this.values().currency || 'TZS');
  protected readonly dueDateInvalid = computed(() => {
    const v = this.values();
    return !!v.invoiceDate && !!v.dueDate && v.dueDate <= v.invoiceDate;
  });

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      this.related.load();
      return;
    }
    this.loading.set(true);
    this.invoices.get(id).subscribe({
      next: (inv) => {
        this.invoice.set(inv);
        this.patch(inv);
        this.related.load({ customerId: inv.customerId, customerName: inv.customerName, tripId: inv.tripId, orderId: inv.orderId });
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the invoice.');
        this.router.navigate(['/finance/invoices']);
      },
    });
  }

  protected addLine(): void {
    this.lineItems.push(this.newLine());
  }

  protected async removeLine(index: number): Promise<void> {
    if (this.lineItems.length <= 1) {
      this.notify.warning('An invoice needs at least one line item.');
      return;
    }
    const line = this.lineItems.at(index).getRawValue();
    if (line.description || line.unitPrice) {
      const ok = await this.confirm.ask({ message: 'Remove this line item?', confirmText: 'Remove', variant: 'danger' });
      if (!ok) {
        return;
      }
    }
    this.lineItems.removeAt(index);
  }

  /** Sets the due date from the "net N days" terms. */
  protected onTermsChange(): void {
    const days = TERM_DAYS[this.form.controls.paymentTerms.value];
    const invoiceDate = this.form.controls.invoiceDate.value;
    if (days && invoiceDate) {
      this.form.controls.dueDate.setValue(addDaysIso(invoiceDate, days));
    }
  }

  protected lineError(index: number, field: string): string | undefined {
    return this.serverErrors()[`lineItems[${index}].${field}`];
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid || this.dueDateInvalid()) {
      this.form.markAllAsTouched();
      this.notify.warning(this.dueDateInvalid() ? 'The due date must be after the invoice date.' : 'Please fill in all required fields with valid values.');
      return;
    }
    if (this.total() < 0) {
      this.notify.warning('The discount cannot be larger than the subtotal plus tax.');
      return;
    }
    const v = this.form.getRawValue();
    const body: InvoiceRequest = {
      customerId: v.customerId,
      tripId: v.tripId,
      orderId: v.orderId,
      invoiceDate: v.invoiceDate,
      dueDate: v.dueDate,
      taxAmount: numberOrNull(v.taxAmount) ?? 0,
      discountAmount: numberOrNull(v.discountAmount) ?? 0,
      paymentTerms: blankToNull(v.paymentTerms),
      currency: v.currency,
      exchangeRate: numberOrNull(v.exchangeRate) ?? 1,
      notes: blankToNull(v.notes),
      lineItems: v.lineItems.map<InvoiceLineItemRequest>((l) => ({
        description: l.description.trim(),
        quantity: numberOrNull(l.quantity),
        unitPrice: numberOrNull(l.unitPrice),
      })),
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.invoices.update(id, body) : this.invoices.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/finance/invoices', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private newLine(description = '', quantity: number | null = 1, unitPrice: number | null = null): LineItemGroup {
    return this.fb.group({
      description: this.fb.control(description, Validators.required),
      quantity: this.fb.control<number | null>(quantity, [Validators.required, Validators.min(0)]),
      unitPrice: this.fb.control<number | null>(unitPrice, [Validators.required, Validators.min(0)]),
    });
  }

  private patch(inv: Invoice): void {
    this.lineItems.clear();
    const lines = inv.lineItems?.length ? inv.lineItems : [];
    for (const l of lines) {
      this.lineItems.push(this.newLine(l.description, l.quantity, l.unitPrice));
    }
    if (!lines.length) {
      this.lineItems.push(this.newLine());
    }
    this.form.patchValue({
      customerId: inv.customerId,
      tripId: inv.tripId,
      orderId: inv.orderId,
      invoiceDate: inv.invoiceDate,
      dueDate: inv.dueDate,
      paymentTerms: inv.paymentTerms ?? '',
      taxAmount: inv.taxAmount,
      discountAmount: inv.discountAmount,
      currency: inv.currency || 'TZS',
      exchangeRate: inv.exchangeRate,
      notes: inv.notes ?? '',
    });
  }
}
