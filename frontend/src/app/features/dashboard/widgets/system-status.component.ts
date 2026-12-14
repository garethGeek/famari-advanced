import { Component, computed, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { DashboardSummary } from '../models/dashboard.models';
import { levelColor } from '../utils/dashboard-ui';
import { ProgressMeterComponent } from './progress-meter.component';

/** "System Status": utilization, fuel efficiency, attendance and cash flow meters (PHP thresholds). */
@Component({
  selector: 'app-system-status',
  imports: [ProgressMeterComponent, DecimalPipe, MoneyPipe],
  template: `
    <app-progress-meter label="Driver utilization" [percent]="s().fleet.driverUtilization"
                        [color]="utilizationColor(s().fleet.driverUtilization)"
                        [text]="(s().fleet.driverUtilization | number: '1.0-1') + '%'" />
    <app-progress-meter label="Fleet utilization" [percent]="s().fleet.fleetUtilization"
                        [color]="utilizationColor(s().fleet.fleetUtilization)"
                        [text]="(s().fleet.fleetUtilization | number: '1.0-1') + '%'" />
    <app-progress-meter label="Fuel efficiency" [percent]="s().fuel.efficiency * 5" [color]="fuelColor()"
                        [text]="(s().fuel.efficiency | number: '1.0-1') + ' L/100km'" />
    <app-progress-meter label="Employee attendance" [percent]="s().hr.attendanceRate"
                        [color]="attendanceColor()"
                        [text]="(s().hr.attendanceRate | number: '1.0-1') + '%'" />
    @if (s().banking.totalBankBalance > 0) {
      <app-progress-meter label="Cash flow (bank balance)" [percent]="s().finance.monthlyProfit > 0 ? 75 : 25"
                          [color]="s().finance.monthlyProfit > 0 ? 'success' : 'danger'"
                          [text]="s().banking.totalBankBalance | money: s().finance.currency : 0" />
    }
  `,
})
export class SystemStatusComponent {
  readonly summary = input.required<DashboardSummary>();

  protected readonly s = this.summary;
  protected readonly fuelColor = computed(() => levelColor(this.summary().fuel.efficiency, 10, 15, false));
  protected readonly attendanceColor = computed(() => levelColor(this.summary().hr.attendanceRate, 90, 75));

  protected utilizationColor(value: number): string {
    return levelColor(value, 80, 60);
  }
}
