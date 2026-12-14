import { DecimalPipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { ChartData, ChartOptions } from 'chart.js';
import { ChartComponent } from '../../../shared/components/chart/chart.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { TrackingSummaryReport } from '../models/tracking.models';
import { efficiencyClass } from '../utils/tracking-utils';

/** Summary report body (PHP tracking/reports/index.blade.php, report_type=summary). */
@Component({
  selector: 'app-summary-report',
  imports: [DecimalPipe, ChartComponent, EmptyStateComponent],
  templateUrl: './summary-report.component.html',
})
export class SummaryReportComponent {
  readonly report = input.required<TrackingSummaryReport>();

  protected readonly efficiencyClass = efficiencyClass;

  /** Distance and fuel per vehicle (PHP "Vehicle Performance" chart). */
  protected readonly performanceChart = computed<ChartData>(() => {
    const rows = this.report().vehicleSummary;
    return {
      labels: rows.map((r) => r.registrationNumber ?? r.vehicleName),
      datasets: [
        { label: 'Distance (km)', data: rows.map((r) => r.totalDistance), backgroundColor: 'rgba(26, 179, 148, 0.7)', yAxisID: 'y' },
        { label: 'Fuel (L)', data: rows.map((r) => r.totalFuel), backgroundColor: 'rgba(248, 172, 89, 0.7)', yAxisID: 'y1' },
      ],
    };
  });

  protected readonly performanceOptions: ChartOptions = {
    scales: {
      y: { beginAtZero: true, position: 'left', title: { display: true, text: 'km' } },
      y1: { beginAtZero: true, position: 'right', grid: { drawOnChartArea: false }, title: { display: true, text: 'L' } },
    },
  };

  protected readonly dailyChart = computed<ChartData>(() => {
    const days = this.report().dailyActivity;
    return {
      labels: days.map((d) => d.label),
      datasets: [
        { label: 'Distance (km)', data: days.map((d) => d.distance), borderColor: '#1ab394', backgroundColor: 'rgba(26, 179, 148, 0.15)', fill: true, tension: 0.3 },
        { label: 'Fuel (L)', data: days.map((d) => d.fuel), borderColor: '#f8ac59', backgroundColor: 'rgba(248, 172, 89, 0.15)', fill: true, tension: 0.3 },
      ],
    };
  });

  protected readonly lineOptions: ChartOptions = { scales: { y: { beginAtZero: true } } };
}
