import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { optionLabel } from '../models/finance-common.models';
import { INCOME_CATEGORIES, INCOME_STATUSES, INCOME_TYPES, Income, IncomeSummary } from '../models/income.models';
import { IncomeService } from '../services/income.service';

/** PHP view finance/income/index (stat cards, filters, records table). Route: /finance/income */
@Component({
  selector: 'app-income-list',
  imports: [
    DatePipe, RouterLink, HumanizePipe, MoneyPipe, PageHeaderComponent, PaginationComponent,
    LoadingComponent, EmptyStateComponent, StatCardComponent, StatusBadgeComponent,
  ],
  templateUrl: './income-list.component.html',
})
export class IncomeListComponent implements OnInit {
  private readonly incomes = inject(IncomeService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Income>((q) => this.incomes.list(q), { sortBy: 'incomeDate', direction: 'desc' });
  protected readonly summary = signal<IncomeSummary | null>(null);
  protected readonly categories = INCOME_CATEGORIES;
  protected readonly statuses = INCOME_STATUSES;
  protected readonly types = INCOME_TYPES;
  protected readonly categoryLabel = (value: string) => optionLabel(INCOME_CATEGORIES, value);

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected async remove(income: Income): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete income record',
      message: `Are you sure you want to delete income ${income.incomeNumber} (${income.title})? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.incomes.delete(income.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.incomes.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
