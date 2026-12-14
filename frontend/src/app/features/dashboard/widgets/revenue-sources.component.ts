import { Component, computed, input } from '@angular/core';
import { ChartData, ChartOptions } from 'chart.js';
import { ChartComponent } from '../../../shared/components/chart/chart.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { FinanceStats, RevenueBreakdown } from '../models/dashboard.models';

type SourceKey = Exclude<keyof RevenueBreakdown, 'total'>;

const SOURCES: { key: SourceKey; label: string }[] = [
  { key: 'trips', label: 'Completed trips' },
  { key: 'invoices', label: 'Customer invoices' },
  { key: 'customerPayments', label: 'Customer payments' },
  { key: 'cashReceipts', label: 'Cash receipts' },
  { key: 'income', label: 'Income' },
];

const BAR_COLOR = '#257de0';
const TICK_INK = '#666666';
const GRID_LINE = '#e7e7e7';

/**
 * Revenue by source (the five PHP revenue sources added into today_revenue / monthly_revenue):
 * ranked horizontal bars for this month, and the exact figures for today and this month below.
 */
@Component({
  selector: 'app-revenue-sources',
  imports: [ChartComponent, MoneyPipe],
  template: `
    @if (finance().monthlyRevenue > 0) {
      <app-chart type="bar" [data]="chartData()" [options]="chartOptions()" height="200px" />
    } @else {
      <p class="text-center text-muted small py-4 mb-0">No revenue recorded this month.</p>
    }
    <div class="table-responsive mt-3">
      <table class="table table-sm mb-0 small">
        <thead>
          <tr>
            <th>Source</th>
            <th class="text-end">Today</th>
            <th class="text-end">This month</th>
          </tr>
        </thead>
        <tbody>
          @for (src of sources; track src.key) {
            <tr>
              <td>{{ src.label }}</td>
              <td class="text-end">{{ finance().todayRevenueBreakdown[src.key] | money: finance().currency : 0 }}</td>
              <td class="text-end">{{ finance().monthlyRevenueBreakdown[src.key] | money: finance().currency : 0 }}</td>
            </tr>
          }
        </tbody>
        <tfoot>
          <tr class="fw-semibold">
            <td>Total</td>
            <td class="text-end">{{ finance().todayRevenue | money: finance().currency : 0 }}</td>
            <td class="text-end">{{ finance().monthlyRevenue | money: finance().currency : 0 }}</td>
          </tr>
        </tfoot>
      </table>
    </div>
  `,
})
export class RevenueSourcesComponent {
  readonly finance = input.required<FinanceStats>();

  protected readonly sources = SOURCES;

  /** This month's sources, largest first. */
  private readonly ranked = computed(() => {
    const month = this.finance().monthlyRevenueBreakdown;
    return SOURCES.map((s) => ({ label: s.label, value: Number(month[s.key] ?? 0) })).sort((a, b) => b.value - a.value);
  });

  protected readonly chartData = computed<ChartData>(() => ({
    labels: this.ranked().map((r) => r.label),
    datasets: [
      {
        label: 'Revenue this month',
        data: this.ranked().map((r) => r.value),
        backgroundColor: BAR_COLOR,
        hoverBackgroundColor: '#1b64be',
        borderRadius: 4,
        maxBarThickness: 18,
      },
    ],
  }));

  protected readonly chartOptions = computed<ChartOptions>(() => {
    const currency = this.finance().currency;
    const format = (v: number) => `${currency} ${Math.round(v).toLocaleString('en-US')}`;
    return {
      indexAxis: 'y',
      plugins: {
        legend: { display: false },
        tooltip: { callbacks: { label: (ctx) => format(Number(ctx.raw ?? 0)) } },
      },
      scales: {
        x: {
          beginAtZero: true,
          grid: { color: GRID_LINE },
          border: { display: false },
          ticks: { color: TICK_INK, maxTicksLimit: 5, callback: (v) => Number(v).toLocaleString('en-US', { notation: 'compact' }) },
        },
        y: { grid: { display: false }, ticks: { color: TICK_INK } },
      },
    };
  });
}
