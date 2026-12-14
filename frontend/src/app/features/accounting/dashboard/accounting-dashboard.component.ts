import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { AccountingDashboard } from '../models/accounting.models';
import { AccountingDashboardService } from '../services/accounting-dashboard.service';

interface HealthIndicator {
  label: string;
  value: string;
  color: string;
  hint: string;
}

/** PHP view accounting/dashboard (summary cards, health indicators, recent activity, quick actions). Route: /accounting */
@Component({
  selector: 'app-accounting-dashboard',
  imports: [DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, StatCardComponent, LoadingComponent, EmptyStateComponent],
  templateUrl: './accounting-dashboard.component.html',
  providers: [DecimalPipe],
})
export class AccountingDashboardComponent implements OnInit {
  private readonly service = inject(AccountingDashboardService);
  private readonly notify = inject(NotificationService);
  private readonly decimal = inject(DecimalPipe);

  protected readonly data = signal<AccountingDashboard | null>(null);
  protected readonly loading = signal(true);

  /** Same thresholds as the PHP labels (success / warning / danger). */
  protected readonly indicators = computed<HealthIndicator[]>(() => {
    const d = this.data();
    if (!d) {
      return [];
    }
    return [
      {
        label: 'Current Ratio',
        value: this.decimal.transform(d.currentRatio, '1.2-2') ?? '0.00',
        color: d.currentRatio >= 1.5 ? 'success' : d.currentRatio >= 1 ? 'warning' : 'danger',
        hint: 'Current assets / current liabilities',
      },
      {
        label: 'Cash Position (Days)',
        value: `${this.decimal.transform(d.cashPositionDays, '1.0-0') ?? '0'} days`,
        color: d.cashPositionDays >= 30 ? 'success' : d.cashPositionDays >= 15 ? 'warning' : 'danger',
        hint: 'Days of this month\'s expenses covered by cash',
      },
      {
        label: 'Debt-to-Equity Ratio',
        value: this.decimal.transform(d.debtToEquityRatio, '1.2-2') ?? '0.00',
        color: d.debtToEquityRatio <= 0.5 ? 'success' : d.debtToEquityRatio <= 1 ? 'warning' : 'danger',
        hint: 'Total liabilities / total equity',
      },
      {
        label: 'Profit Margin',
        value: `${this.decimal.transform(d.profitMargin, '1.1-1') ?? '0.0'}%`,
        color: d.profitMargin >= 10 ? 'success' : d.profitMargin >= 5 ? 'warning' : 'danger',
        hint: 'This month: (revenue - expenses) / revenue',
      },
    ];
  });

  ngOnInit(): void {
    this.service.dashboard().subscribe({
      next: (d) => {
        this.data.set(d);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the accounting dashboard.');
      },
    });
  }

  protected activityIcon(type: string): string {
    return type === 'payment' ? 'cash-coin text-success' : type === 'invoice' ? 'receipt text-info' : 'journal-text text-primary';
  }
}
