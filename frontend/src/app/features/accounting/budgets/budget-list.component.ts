import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { Budget, BudgetSummary } from '../models/accounting.models';
import { BudgetService } from '../services/budget.service';

/** PHP view accounting/budgeting/index (4 cards, budget list, delete). Route: /accounting/budgets */
@Component({
  selector: 'app-budget-list',
  imports: [DatePipe, MoneyPipe, PageHeaderComponent, StatCardComponent, StatusBadgeComponent, PaginationComponent, LoadingComponent, EmptyStateComponent],
  templateUrl: './budget-list.component.html',
})
export class BudgetListComponent implements OnInit {
  private readonly budgets = inject(BudgetService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Budget>((q) => this.budgets.list(q), { sortBy: 'startDate', direction: 'desc', size: 20 });
  protected readonly summary = signal<BudgetSummary | null>(null);

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected statusColor(status: string): string {
    return status === 'ACTIVE' ? 'success' : status === 'CLOSED' ? 'secondary' : 'warning';
  }

  protected async remove(budget: Budget): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete budget',
      message: `Are you sure you want to delete the budget "${budget.budgetName}" and its ${budget.lineCount} line(s)?`,
      confirmText: 'Delete',
      variant: 'danger',
    });
    if (!ok) {
      return;
    }
    this.budgets.delete(budget.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.budgets.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
