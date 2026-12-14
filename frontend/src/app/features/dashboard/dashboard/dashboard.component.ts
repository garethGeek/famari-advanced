import { Component, computed, inject, signal } from '@angular/core';
import { formatDate } from '@angular/common';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { DashboardService } from '../services/dashboard.service';
import { BusinessInsightsComponent } from '../widgets/business-insights.component';
import { FleetActivityTableComponent } from '../widgets/fleet-activity-table.component';
import { FleetStatusBarComponent } from '../widgets/fleet-status-bar.component';
import { GpsTrackingPanelComponent } from '../widgets/gps-tracking-panel.component';
import { KpiCardsComponent } from '../widgets/kpi-cards.component';
import { ModuleSummaryCardsComponent } from '../widgets/module-summary-cards.component';
import { RecentActivitiesComponent } from '../widgets/recent-activities.component';
import { RevenueSourcesComponent } from '../widgets/revenue-sources.component';
import { SystemStatusComponent } from '../widgets/system-status.component';
import { UpcomingMaintenanceTableComponent } from '../widgets/upcoming-maintenance-table.component';
import { WidgetErrorComponent } from '../widgets/widget-error.component';

/**
 * Landing page after login (PHP resources/views/dashboard.blade.php).
 * The KPIs and the three lists load in parallel; every widget has its own loading and error state.
 */
@Component({
  selector: 'app-dashboard',
  imports: [
    RouterLink,
    PageHeaderComponent,
    LoadingComponent,
    WidgetErrorComponent,
    KpiCardsComponent,
    ModuleSummaryCardsComponent,
    BusinessInsightsComponent,
    FleetActivityTableComponent,
    RecentActivitiesComponent,
    SystemStatusComponent,
    FleetStatusBarComponent,
    RevenueSourcesComponent,
    GpsTrackingPanelComponent,
    UpcomingMaintenanceTableComponent,
  ],
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent {
  private readonly api = inject(DashboardService);

  protected readonly summary = rxResource({ stream: () => this.api.summary() });
  protected readonly vehicleActivities = rxResource({ stream: () => this.api.vehicleActivities() });
  protected readonly recentActivities = rxResource({ stream: () => this.api.recentActivities() });
  protected readonly upcomingMaintenance = rxResource({ stream: () => this.api.upcomingMaintenance() });

  protected readonly welcomeDismissed = signal(false);

  /** Summary data, or undefined while loading or after an error (value() throws in the error state). */
  protected readonly data = computed(() => (this.summary.error() ? undefined : this.summary.value()));

  protected readonly busy = computed(
    () =>
      this.summary.isLoading() ||
      this.vehicleActivities.isLoading() ||
      this.recentActivities.isLoading() ||
      this.upcomingMaintenance.isLoading(),
  );

  protected readonly subtitle = computed(() => {
    const generatedAt = this.data()?.generatedAt;
    const base = 'Fleet, finance and operations at a glance';
    return generatedAt ? `${base} · updated ${formatDate(generatedAt, 'HH:mm', 'en-US')}` : base;
  });

  protected readonly skeletons = [1, 2, 3, 4];

  protected refresh(): void {
    this.summary.reload();
    this.vehicleActivities.reload();
    this.recentActivities.reload();
    this.upcomingMaintenance.reload();
  }
}
