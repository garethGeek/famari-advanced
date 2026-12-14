import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { optionLabel } from '../models/finance-common.models';
import { EXPENSE_PAYMENT_METHODS, Expense, ExpenseCategoryTotal } from '../models/expense.models';
import { ExpenseService } from '../services/expense.service';

/** PHP view finance/expenses/show (details, vehicle panel, quick actions, category statistics). Route: /finance/expenses/:id */
@Component({
  selector: 'app-expense-detail',
  imports: [DatePipe, DecimalPipe, RouterLink, HumanizePipe, MoneyPipe, PageHeaderComponent, LoadingComponent, StatusBadgeComponent],
  templateUrl: './expense-detail.component.html',
})
export class ExpenseDetailComponent implements OnInit {
  private readonly expenses = inject(ExpenseService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly expense = signal<Expense | null>(null);
  protected readonly categoryTotals = signal<ExpenseCategoryTotal[]>([]);
  protected readonly loading = signal(true);
  protected readonly methodLabel = (v: string | null) => optionLabel(EXPENSE_PAYMENT_METHODS, v);

  /** Totals of this expense's category (the PHP "Category Statistics" panel). */
  protected readonly categoryStats = computed(() => {
    const e = this.expense();
    return e ? this.categoryTotals().find((c) => c.category === e.category) ?? null : null;
  });

  ngOnInit(): void {
    this.expenses.get(this.id()).subscribe({
      next: (e) => {
        this.expense.set(e);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the expense.');
        this.router.navigate(['/finance/expenses']);
      },
    });
    this.expenses.summary().subscribe({ next: (s) => this.categoryTotals.set(s.byCategory ?? []), error: () => this.categoryTotals.set([]) });
  }

  protected async remove(): Promise<void> {
    const e = this.expense();
    if (!e) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete expense',
      message: 'Are you sure you want to delete this expense?',
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.expenses.delete(e.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/finance/expenses']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
