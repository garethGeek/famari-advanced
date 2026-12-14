import { Component, computed, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { DashboardSummary } from '../models/dashboard.models';

/** Top row: active vehicles, active trips, today's revenue, maintenance due (PHP dashboard first row). */
@Component({
  selector: 'app-kpi-cards',
  imports: [StatCardComponent, MoneyPipe, DecimalPipe],
  template: `
    <div class="row g-3">
      <div class="col-sm-6 col-xl-3">
        <app-stat-card label="Active Vehicles" icon="car-front" color="success"
                       [value]="s().fleet.activeVehicles"
                       [note]="(s().fleet.fleetUtilization | number: '1.0-0') + '% of ' + s().fleet.totalVehicles + ' total vehicles'" />
      </div>
      <div class="col-sm-6 col-xl-3">
        <app-stat-card label="Active Trips" icon="truck" color="info"
                       [value]="s().trips.activeTrips"
                       [note]="s().trips.completedToday + ' completed today'" />
      </div>
      <div class="col-sm-6 col-xl-3">
        <app-stat-card label="Revenue (today)" icon="cash-coin" color="primary"
                       [value]="s().finance.todayRevenue | money: s().finance.currency : 0"
                       note="Today's earnings" />
      </div>
      <div class="col-sm-6 col-xl-3">
        <app-stat-card label="Maintenance Due" [icon]="dueIcon()" [color]="dueColor()"
                       [value]="s().maintenance.vehiclesDue"
                       [note]="'Vehicles need service (' + s().maintenance.alertWindowDays + ' days)'" />
      </div>
    </div>
  `,
})
export class KpiCardsComponent {
  readonly summary = input.required<DashboardSummary>();

  protected readonly s = this.summary;
  protected readonly dueIcon = computed(() => (this.summary().maintenance.vehiclesDue > 0 ? 'exclamation-triangle' : 'check-circle'));
  protected readonly dueColor = computed(() => (this.summary().maintenance.vehiclesDue > 0 ? 'danger' : 'success'));
}
