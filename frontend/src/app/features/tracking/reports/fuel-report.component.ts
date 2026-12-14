import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { ChartData, ChartOptions } from 'chart.js';
import { ChartComponent } from '../../../shared/components/chart/chart.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { FuelLevelStatus, TrackingFuelReport } from '../models/tracking.models';
import { efficiencyClass, fuelLevelColor, percentWidth } from '../utils/tracking-utils';

const FUEL_TYPE_COLORS = ['#1ab394', '#f8ac59', '#23c6c8', '#ed5565', '#1c84c6', '#a7b1c2'];

const LEVEL_BADGES: Record<FuelLevelStatus, string> = {
  NO_READING: 'secondary',
  CRITICAL: 'danger',
  LOW: 'warning',
  NORMAL: 'success',
  FULL: 'primary',
};

/** Fuel report body (PHP tracking/reports/fuel.blade.php). */
@Component({
  selector: 'app-fuel-report',
  imports: [DatePipe, DecimalPipe, MoneyPipe, HumanizePipe, ChartComponent, EmptyStateComponent],
  templateUrl: './fuel-report.component.html',
})
export class FuelReportComponent {
  readonly report = input.required<TrackingFuelReport>();

  protected readonly efficiencyClass = efficiencyClass;
  protected readonly fuelLevelColor = fuelLevelColor;
  protected readonly percentWidth = percentWidth;
  protected readonly levelBadge = (s: FuelLevelStatus) => LEVEL_BADGES[s] ?? 'secondary';

  protected readonly totalCost = computed(() => this.report().fuelData.reduce((sum, r) => sum + (r.costEstimate ?? 0), 0));

  protected readonly dailyChart = computed<ChartData>(() => {
    const days = this.report().dailyFuelConsumption;
    return {
      labels: days.map((d) => d.label),
      datasets: [{ label: 'Fuel consumed (L)', data: days.map((d) => d.fuel), borderColor: '#f8ac59', backgroundColor: 'rgba(248, 172, 89, 0.15)', fill: true, tension: 0.3 }],
    };
  });

  protected readonly efficiencyChart = computed<ChartData>(() => {
    const rows = this.vehicleRows();
    return {
      labels: rows.map((r) => r.label),
      datasets: [{ label: 'Efficiency (km/L)', data: rows.map((r) => r.efficiency), backgroundColor: rows.map((r) => (r.efficiency > 15 ? '#1ab394' : r.efficiency > 10 ? '#f8ac59' : '#ed5565')) }],
    };
  });

  protected readonly monthlyChart = computed<ChartData>(() => {
    const months = this.report().monthlyCosts;
    return {
      labels: months.map((m) => m.month),
      datasets: [
        { label: `Cost (${this.report().currency})`, data: months.map((m) => m.cost), borderColor: '#ed5565', backgroundColor: 'rgba(237, 85, 101, 0.15)', fill: true, tension: 0.3, yAxisID: 'y' },
        { label: 'Fuel (L)', data: months.map((m) => m.fuel), borderColor: '#1c84c6', tension: 0.3, yAxisID: 'y1' },
      ],
    };
  });

  protected readonly fuelTypeChart = computed<ChartData>(() => {
    const types = this.report().fuelTypeDistribution;
    return {
      labels: types.map((t) => t.fuelType.charAt(0) + t.fuelType.slice(1).toLowerCase()),
      datasets: [{ data: types.map((t) => t.consumption), backgroundColor: FUEL_TYPE_COLORS.slice(0, types.length) }],
    };
  });

  protected readonly lineOptions: ChartOptions = { scales: { y: { beginAtZero: true } } };
  protected readonly barOptions: ChartOptions = { plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true } } };
  protected readonly dualAxisOptions: ChartOptions = {
    scales: {
      y: { beginAtZero: true, position: 'left' },
      y1: { beginAtZero: true, position: 'right', grid: { drawOnChartArea: false } },
    },
  };
  protected readonly doughnutOptions: ChartOptions = { plugins: { legend: { position: 'bottom' } } };

  /** One bar per vehicle (a vehicle with two sensors shares one trip efficiency). */
  private readonly vehicleRows = computed(() => {
    const seen = new Map<number, { label: string; efficiency: number }>();
    for (const r of this.report().fuelData) {
      if (!seen.has(r.vehicleId)) {
        seen.set(r.vehicleId, { label: r.registrationNumber ?? r.vehicleName, efficiency: r.efficiency });
      }
    }
    return [...seen.values()];
  });
}
