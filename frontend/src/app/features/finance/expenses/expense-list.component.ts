import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, SlicePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { optionLabel } from '../models/finance-common.models';
import { EXPENSE_CATEGORIES, EXPENSE_PAYMENT_METHODS, Expense, ExpenseSummary } from '../models/expense.models';
import { ExpenseService } from '../services/expense.service';

/** PHP view finance/expenses/index (4 stat cards, filters, table). Route: /finance/expenses */
@Component({
  selector: 'app-expense-list',
  imports: [
    DatePipe, SlicePipe, RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent,
    EmptyStateComponent, StatCardComponent,
  ],
  templateUrl: './expense-list.component.html',
})
export class ExpenseListComponent implements OnInit {
  private readonly expenses = inject(ExpenseService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Expense>((q) => this.expenses.list(q), { sortBy: 'expenseDate', direction: 'desc' });
  protected readonly summary = signal<ExpenseSummary | null>(null);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly categories = EXPENSE_CATEGORIES;
  protected readonly methods = EXPENSE_PAYMENT_METHODS;
  protected readonly methodLabel = (v: string | null) => optionLabel(EXPENSE_PAYMENT_METHODS, v);

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
  }

  protected async remove(expense: Expense): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete expense',
      message: `Are you sure you want to delete this ${expense.categoryLabel.toLowerCase()} expense of ${expense.amount} on ${expense.expenseDate}?`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.expenses.delete(expense.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.expenses.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
