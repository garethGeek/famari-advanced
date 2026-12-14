import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { TrackingDashboard, VehicleTrackingStatus } from '../models/tracking.models';
import { TimeAgoPipe } from '../pipes/time-ago.pipe';
import { TrackingDashboardService } from '../services/tracking-dashboard.service';
import { deviceTypeLabel, percentWidth } from '../utils/tracking-utils';

/** Refresh interval of the dashboard (PHP reloaded the page every 30 s). */
const REFRESH_MS = 30_000;

/** GPS tracking dashboard (PHP tracking/index.blade.php). */
@Component({
  selector: 'app-tracking-dashboard',
  imports: [RouterLink, PageHeaderComponent, StatCardComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, TimeAgoPipe],
  templateUrl: './tracking-dashboard.component.html',
})
export class TrackingDashboardComponent implements OnInit, OnDestroy {
  private readonly service = inject(TrackingDashboardService);
  private readonly notify = inject(NotificationService);

  protected readonly dashboard = signal<TrackingDashboard | null>(null);
  protected readonly loading = signal(false);
  protected readonly vehicles = new PagedList<VehicleTrackingStatus>((q) => this.service.vehicles(q), {
    sortBy: 'registrationNumber',
    direction: 'asc',
  });
  protected readonly deviceTypeLabel = deviceTypeLabel;
  protected readonly percentWidth = percentWidth;

  private timer?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    this.loadDashboard();
    this.vehicles.load();
    this.timer = setInterval(() => this.refresh(), REFRESH_MS);
  }

  ngOnDestroy(): void {
    clearInterval(this.timer);
  }

  protected refresh(): void {
    this.loadDashboard();
    this.vehicles.load();
  }

  private loadDashboard(): void {
    this.loading.set(true);
    this.service.dashboard().subscribe({
      next: (d) => {
        this.dashboard.set(d);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the tracking dashboard.');
      },
    });
  }
}
