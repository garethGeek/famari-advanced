import { Component, computed, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { DashboardSummary } from '../models/dashboard.models';
import { levelColor } from '../utils/dashboard-ui';
import { ProgressMeterComponent } from './progress-meter.component';

/** "Business Insights": financial health, workshop, inventory and HR meters (PHP thresholds and widths). */
@Component({
  selector: 'app-business-insights',
  imports: [ProgressMeterComponent, MoneyPipe, DecimalPipe],
  template: `
    <div class="card">
      <div class="card-header"><i class="bi bi-bar-chart me-1"></i>Business Insights</div>
      <div class="card-body">
        <div class="row g-4">
          <div class="col-sm-6 col-xl-3">
            <h6 class="text-success"><i class="bi bi-cash-coin me-1"></i>Financial Health</h6>
            <app-progress-meter label="Profit margin" [percent]="marginWidth()" [color]="marginColor()"
                                [text]="(s().finance.profitMargin | number: '1.0-1') + '%'" />
            <div class="small">
              <div><strong>Revenue per vehicle:</strong> {{ s().finance.revenuePerVehicle | money: currency() : 0 }}</div>
              <div><strong>Today's expenses:</strong> {{ s().finance.todayExpenses | money: currency() : 0 }}</div>
            </div>
          </div>

          <div class="col-sm-6 col-xl-3">
            <h6 class="text-warning"><i class="bi bi-wrench-adjustable me-1"></i>Workshop Status</h6>
            <app-progress-meter label="Maintenance due" [percent]="dueWidth()" [color]="dueColor()"
                                [text]="s().maintenance.vehiclesDue + ' vehicles'" />
            <div class="small">
              <div><strong>Pending:</strong> {{ s().maintenance.pendingRequests }} requests</div>
              <div><strong>In progress:</strong> {{ s().maintenance.inProgressRequests }} services</div>
            </div>
          </div>

          <div class="col-sm-6 col-xl-3">
            <h6 class="text-info"><i class="bi bi-boxes me-1"></i>Inventory Status</h6>
            <app-progress-meter label="Stock level" [percent]="stockWidth()" [color]="stockColor()"
                                [text]="s().inventory.lowStockItems + ' low items'" />
            <div class="small">
              <div><strong>Low stock:</strong> {{ s().inventory.lowStockItems }} items</div>
              <div><strong>Total value:</strong> {{ s().inventory.stockValue | money: currency() : 0 }}</div>
            </div>
          </div>

          <div class="col-sm-6 col-xl-3">
            <h6 class="text-primary"><i class="bi bi-people me-1"></i>HR Analytics</h6>
            <app-progress-meter label="Attendance" [percent]="s().hr.attendanceRate" [color]="attendanceColor()"
                                [text]="(s().hr.attendanceRate | number: '1.0-1') + '%'" />
            <div class="small">
              <div><strong>Present today:</strong> {{ s().hr.presentToday }}/{{ s().hr.totalEmployees }}</div>
              <div><strong>Devices active:</strong> {{ s().hr.activeZktecoDevices }}/{{ s().hr.totalZktecoDevices }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
})
export class BusinessInsightsComponent {
  readonly summary = input.required<DashboardSummary>();

  protected readonly s = this.summary;
  protected readonly currency = computed(() => this.summary().finance.currency);

  protected readonly marginWidth = computed(() => Math.min(Math.abs(this.summary().finance.profitMargin), 100));
  protected readonly marginColor = computed(() => {
    const m = this.summary().finance.profitMargin;
    return m > 20 ? 'success' : m > 10 ? 'warning' : 'danger';
  });

  protected readonly dueWidth = computed(() => {
    const { vehiclesDue } = this.summary().maintenance;
    return vehiclesDue > 0 ? Math.min((vehiclesDue / Math.max(this.summary().fleet.totalVehicles, 1)) * 100, 100) : 100;
  });
  protected readonly dueColor = computed(() => levelColor(this.summary().maintenance.vehiclesDue, 0, 3, false));

  protected readonly stockWidth = computed(() => {
    const { totalItems, lowStockItems } = this.summary().inventory;
    return totalItems > 0 ? Math.max(100 - (lowStockItems / totalItems) * 100, 20) : 0;
  });
  protected readonly stockColor = computed(() => levelColor(this.summary().inventory.lowStockItems, 0, 5, false));

  protected readonly attendanceColor = computed(() => levelColor(this.summary().hr.attendanceRate, 90, 75));
}
