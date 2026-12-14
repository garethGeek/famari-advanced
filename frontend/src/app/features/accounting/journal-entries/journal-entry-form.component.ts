import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormArray, FormControl, FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { JOURNAL_REFERENCE_TYPES, JournalEntryRequest } from '../models/accounting.models';
import { JournalEntryService } from '../services/journal-entry.service';

type LineGroup = FormGroup<{
  accountId: FormControl<number | null>;
  description: FormControl<string>;
  debitAmount: FormControl<number | null>;
  creditAmount: FormControl<number | null>;
}>;

const num = (v: unknown): number => {
  const n = Number(v);
  return Number.isFinite(n) ? n : 0;
};
const round2 = (n: number): number => Math.round(n * 100) / 100;
const todayIso = (): string => {
  const d = new Date();
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
};

/**
 * PHP view accounting/journal-entries/create: header, account lines with debit/credit, live totals and
 * the "balanced" alert. Saved as a draft; posting happens from the list. Route: /accounting/journal-entries/new
 */
@Component({
  selector: 'app-journal-entry-form',
  imports: [ReactiveFormsModule, RouterLink, MoneyPipe, PageHeaderComponent, FieldErrorComponent],
  templateUrl: './journal-entry-form.component.html',
})
export class JournalEntryFormComponent implements OnInit {
  private readonly journals = inject(JournalEntryService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly referenceTypes = JOURNAL_REFERENCE_TYPES;
  protected readonly accounts = signal<Lookup[]>([]);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly lines: FormArray<LineGroup> = this.fb.array<LineGroup>([this.newLine(), this.newLine()]);

  protected readonly form = this.fb.group({
    transactionDate: [todayIso(), Validators.required],
    referenceType: ['manual'],
    description: ['', [Validators.required, Validators.maxLength(2000)]],
    details: this.lines,
  });

  private readonly values = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  protected readonly totalDebits = computed(() => round2((this.values().details ?? []).reduce((s, l) => s + num(l?.debitAmount), 0)));
  protected readonly totalCredits = computed(() => round2((this.values().details ?? []).reduce((s, l) => s + num(l?.creditAmount), 0)));
  protected readonly difference = computed(() => round2(this.totalDebits() - this.totalCredits()));
  protected readonly hasAmounts = computed(() => this.totalDebits() > 0 || this.totalCredits() > 0);
  protected readonly balanced = computed(() => this.hasAmounts() && this.difference() === 0);
  /** Lines with an account and exactly one of debit/credit (the API skips empty lines). */
  protected readonly usableLines = computed(
    () => (this.values().details ?? []).filter((l) => l?.accountId && (num(l.debitAmount) > 0) !== (num(l.creditAmount) > 0)).length,
  );

  ngOnInit(): void {
    this.lookups.accounts({ activeOnly: true }).subscribe({
      next: (a) => this.accounts.set(a),
      error: (e) => this.notify.httpError(e, 'Could not load the accounts.'),
    });
  }

  protected addLine(): void {
    this.lines.push(this.newLine());
  }

  protected async removeLine(index: number): Promise<void> {
    if (this.lines.length <= 2) {
      this.notify.warning('A journal entry needs at least two lines.');
      return;
    }
    const line = this.lines.at(index).getRawValue();
    if (line.accountId || num(line.debitAmount) || num(line.creditAmount)) {
      const ok = await this.confirm.ask({ message: 'Remove this line?', confirmText: 'Remove', variant: 'danger' });
      if (!ok) {
        return;
      }
    }
    this.lines.removeAt(index);
  }

  /** As in PHP: typing a debit clears the credit of the same line and vice versa. */
  protected onAmount(index: number, side: 'debit' | 'credit'): void {
    const line = this.lines.at(index).controls;
    const value = side === 'debit' ? line.debitAmount.value : line.creditAmount.value;
    if (num(value) > 0) {
      (side === 'debit' ? line.creditAmount : line.debitAmount).setValue(null);
    }
  }

  protected lineError(index: number, field: string): string | undefined {
    return this.serverErrors()[`details[${index}].${field}`];
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (!this.balanced()) {
      this.notify.warning('Journal entry must be balanced (total debits must equal total credits).');
      return;
    }
    if (this.usableLines() < 2) {
      this.notify.warning('Enter at least two lines with an account and an amount.');
      return;
    }
    const v = this.form.getRawValue();
    const body: JournalEntryRequest = {
      transactionDate: v.transactionDate,
      referenceType: v.referenceType || null,
      description: v.description.trim(),
      details: v.details
        .filter((l) => l.accountId && (num(l.debitAmount) > 0 || num(l.creditAmount) > 0))
        .map((l) => ({
          accountId: Number(l.accountId),
          description: l.description.trim() || null,
          debitAmount: num(l.debitAmount) > 0 ? round2(num(l.debitAmount)) : null,
          creditAmount: num(l.creditAmount) > 0 ? round2(num(l.creditAmount)) : null,
        })),
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.journals.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/accounting/journal-entries']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private newLine(): LineGroup {
    return this.fb.group({
      accountId: this.fb.control<number | null>(null),
      description: ['', Validators.maxLength(2000)],
      debitAmount: this.fb.control<number | null>(null, Validators.min(0)),
      creditAmount: this.fb.control<number | null>(null, Validators.min(0)),
    });
  }
}
