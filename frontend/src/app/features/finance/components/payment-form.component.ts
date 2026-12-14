import { Component, effect, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { Option, PaymentRequest } from '../models/finance-common.models';
import { blankToNull, numberOrNull, todayIso } from '../utils/finance-form.utils';

/**
 * "Record Payment" form used by income, revenue and invoices (PHP payment modals / cards).
 * Emits the request; the parent calls the API and passes back saving and server errors.
 */
@Component({
  selector: 'app-finance-payment-form',
  imports: [ReactiveFormsModule, FieldErrorComponent, MoneyPipe],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
      <div class="alert alert-info py-2 small">
        Amount due: <strong>{{ amountDue() | money: currency() }}</strong>
      </div>
      <div class="row g-3">
        <div class="col-sm-6">
          <label class="form-label required" for="pf-amount">Payment Amount</label>
          <div class="input-group">
            <span class="input-group-text">{{ currency() }}</span>
            <input id="pf-amount" type="number" step="0.01" min="0.01" [max]="amountDue()" class="form-control" formControlName="paymentAmount" />
          </div>
          <app-field-error [control]="form.controls.paymentAmount" label="Payment amount" [server]="serverErrors()['paymentAmount']" [tick]="tick()" />
        </div>
        <div class="col-sm-6">
          <label class="form-label required" for="pf-date">Payment Date</label>
          <input id="pf-date" type="date" class="form-control" formControlName="paymentDate" />
          <app-field-error [control]="form.controls.paymentDate" label="Payment date" [server]="serverErrors()['paymentDate']" [tick]="tick()" />
        </div>
        <div class="col-sm-6">
          <label class="form-label required" for="pf-method">Payment Method</label>
          <select id="pf-method" class="form-select" formControlName="paymentMethod">
            <option value="">Select Method</option>
            @for (m of methods(); track m.value) {
              <option [value]="m.value">{{ m.label }}</option>
            }
          </select>
          <app-field-error [control]="form.controls.paymentMethod" label="Payment method" [server]="serverErrors()['paymentMethod']" [tick]="tick()" />
        </div>
        <div class="col-sm-6">
          <label class="form-label" for="pf-ref">Reference Number</label>
          <input id="pf-ref" class="form-control" formControlName="referenceNumber" placeholder="Transaction reference" />
          <app-field-error [control]="form.controls.referenceNumber" label="Reference number" [server]="serverErrors()['referenceNumber']" [tick]="tick()" />
        </div>
        <div class="col-12">
          <label class="form-label" for="pf-notes">Notes</label>
          <textarea id="pf-notes" rows="2" class="form-control" formControlName="notes"></textarea>
        </div>
      </div>
      <div class="d-flex justify-content-end gap-2 mt-3">
        @if (showCancel()) {
          <button type="button" class="btn btn-light border" (click)="cancelled.emit()">Cancel</button>
        }
        <button type="submit" class="btn btn-success" [disabled]="saving()">
          @if (saving()) { <span class="spinner-border spinner-border-sm me-1"></span> }
          <i class="bi bi-cash-coin me-1"></i>Record Payment
        </button>
      </div>
    </form>
  `,
})
export class PaymentFormComponent {
  private readonly fb = inject(NonNullableFormBuilder);

  readonly amountDue = input(0);
  readonly currency = input('TZS');
  readonly methods = input<readonly Option[]>([]);
  readonly saving = input(false);
  readonly serverErrors = input<Record<string, string>>({});
  readonly showCancel = input(false);
  readonly submitted = output<PaymentRequest>();
  readonly cancelled = output<void>();

  protected readonly tick = signal(0);
  protected readonly form = this.fb.group({
    paymentAmount: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.01)]),
    paymentDate: [todayIso(), Validators.required],
    paymentMethod: ['', Validators.required],
    referenceNumber: ['', Validators.maxLength(100)],
    notes: [''],
  });

  constructor() {
    // Pre-fill the full amount due (PHP forms default to the balance) and cap the amount at it.
    effect(() => {
      const due = this.amountDue();
      const amount = this.form.controls.paymentAmount;
      amount.setValidators([Validators.required, Validators.min(0.01), Validators.max(due)]);
      amount.setValue(due > 0 ? due : null);
      this.form.controls.paymentDate.setValue(todayIso());
    });
  }

  protected submit(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.submitted.emit({
      paymentAmount: numberOrNull(v.paymentAmount),
      paymentDate: v.paymentDate,
      paymentMethod: v.paymentMethod,
      referenceNumber: blankToNull(v.referenceNumber),
      notes: blankToNull(v.notes),
    });
  }
}
