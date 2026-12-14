import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { ACCOUNT_TYPES, ACCOUNT_TYPE_COLORS, AccountType, TrialBalance, optionLabel } from '../models/accounting.models';
import { AccountingReportService } from '../services/accounting-report.service';

const todayIso = (): string => {
  const d = new Date();
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
};

/**
 * PHP view accounting/reports/trial-balance: filters, debit/credit columns, totals and balance status,
 * account type summary and the balance sheet check. Excel/PDF export became CSV download and print.
 * Route: /accounting/reports/trial-balance
 */
@Component({
  selector: 'app-trial-balance',
  imports: [DatePipe, ReactiveFormsModule, MoneyPipe, PageHeaderComponent, LoadingComponent, EmptyStateComponent],
  templateUrl: './trial-balance.component.html',
})
export class TrialBalanceComponent implements OnInit {
  private readonly reports = inject(AccountingReportService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly types = ACCOUNT_TYPES;
  protected readonly typeColors = ACCOUNT_TYPE_COLORS;
  protected readonly report = signal<TrialBalance | null>(null);
  protected readonly loading = signal(false);

  protected readonly filters = this.fb.group({
    asOfDate: [todayIso()],
    accountType: [''],
  });

  ngOnInit(): void {
    this.load();
  }

  protected typeLabel(type: AccountType): string {
    return optionLabel(this.types, type);
  }

  protected load(): void {
    const f = this.filters.getRawValue();
    this.loading.set(true);
    this.reports.trialBalance(f.asOfDate, f.accountType).subscribe({
      next: (r) => {
        this.report.set(r);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the trial balance.');
      },
    });
  }

  protected reset(): void {
    this.filters.reset({ asOfDate: todayIso(), accountType: '' });
    this.load();
  }

  protected print(): void {
    window.print();
  }

  protected exportCsv(): void {
    const r = this.report();
    if (!r) {
      return;
    }
    const esc = (v: string | number) => `"${String(v).replace(/"/g, '""')}"`;
    const rows = [
      ['Account Code', 'Account Name', 'Account Type', 'Debit Balance', 'Credit Balance'],
      ...r.rows.map((x) => [x.accountCode, x.accountName, this.typeLabel(x.accountType), x.debit.toFixed(2), x.credit.toFixed(2)]),
      ['', 'TOTALS', '', r.totalDebits.toFixed(2), r.totalCredits.toFixed(2)],
    ];
    const csv = rows.map((row) => row.map(esc).join(',')).join('\r\n');
    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
    const a = document.createElement('a');
    a.href = url;
    a.download = `trial-balance-${r.asOfDate}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }
}
