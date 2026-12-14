import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { BankCashOverview, BankTransaction } from '../models/accounting.models';
import { BankCashService } from '../services/bank-cash.service';

/**
 * PHP view accounting/bank-cash/index: bank account cards, recent transactions (account filter, running
 * balance) and this month's cash inflows/outflows. Route: /accounting/bank-cash
 */
@Component({
  selector: 'app-bank-cash',
  imports: [DatePipe, MoneyPipe, HumanizePipe, PageHeaderComponent, StatCardComponent, LoadingComponent, EmptyStateComponent],
  templateUrl: './bank-cash.component.html',
})
export class BankCashComponent implements OnInit {
  private readonly bank = inject(BankCashService);
  private readonly notify = inject(NotificationService);

  protected readonly overview = signal<BankCashOverview | null>(null);
  protected readonly loading = signal(true);
  protected readonly accountFilter = signal<number | null>(null);
  protected readonly transactions = signal<BankTransaction[]>([]);
  protected readonly loadingTransactions = signal(false);

  ngOnInit(): void {
    this.bank.overview().subscribe({
      next: (o) => {
        this.overview.set(o);
        this.transactions.set(o.recentTransactions);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load bank & cash data.');
      },
    });
  }

  protected filterByAccount(value: string): void {
    const id = value ? Number(value) : null;
    this.accountFilter.set(id);
    this.loadingTransactions.set(true);
    this.bank.overview(id).subscribe({
      next: (o) => {
        this.transactions.set(o.recentTransactions);
        this.loadingTransactions.set(false);
      },
      error: (err) => {
        this.loadingTransactions.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected isMoneyIn(t: BankTransaction): boolean {
    return t.transactionType === 'DEPOSIT' || t.transactionType === 'TRANSFER_IN';
  }

  /** Share of a part in a total, 0-100 (PHP progress bar widths). */
  protected percent(part: number | null | undefined, total: number | null | undefined): number {
    const t = Number(total ?? 0);
    return t > 0 ? Math.min(100, Math.round((Number(part ?? 0) / t) * 100)) : 0;
  }
}
