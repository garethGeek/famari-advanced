import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardSummary } from '../models/dashboard.models';

interface QuickAction {
  label: string;
  hint: string;
  icon: string;
  link: string;
  queryParams?: Record<string, string | number>;
  color: string;
}

/** "GPS Tracking & Fleet Management": four tracking tiles and the quick actions (PHP dashboard GPS section). */
@Component({
  selector: 'app-gps-tracking-panel',
  imports: [RouterLink],
  styles: `
    .gps-tile {
      border-radius: 0.5rem;
      color: #fff;
      padding: 1.25rem;
      text-align: center;
      height: 100%;
    }
    .gps-tile .bi { font-size: 2.25rem; }
    .gps-tile .tile-value { font-size: 1.75rem; font-weight: 600; line-height: 1.2; }
    .gps-tile small { opacity: 0.85; }
    .tile-lazur { background: linear-gradient(135deg, #23c6c8 0%, #1ab394 100%); }
    .tile-yellow { background: linear-gradient(135deg, #f8ac59 0%, #f39c12 100%); }
    .tile-navy { background: linear-gradient(135deg, #2f4050 0%, #1c3a4a 100%); }
    .tile-red { background: linear-gradient(135deg, #ed5565 0%, #d73527 100%); }
    .quick-action .bi { font-size: 1.4rem; }
  `,
  template: `
    <div class="row g-3">
      <div class="col-sm-6 col-xl-3">
        <div class="gps-tile tile-lazur">
          <i class="bi bi-geo-alt"></i>
          <div class="tile-value">{{ s().tracking.trackedVehicles }}/{{ s().fleet.totalVehicles }}</div>
          <div class="fw-semibold">Live Tracking</div>
          <small class="d-block mb-2">Vehicles being tracked</small>
          <a routerLink="/tracking/live" class="btn btn-light btn-sm"><i class="bi bi-eye me-1"></i>View Live Map</a>
        </div>
      </div>
      <div class="col-sm-6 col-xl-3">
        <div class="gps-tile tile-yellow">
          <i class="bi bi-signpost-split"></i>
          <div class="tile-value">{{ s().trips.activeTrips }}</div>
          <div class="fw-semibold">Active Trips</div>
          <small class="d-block mb-2">Currently in progress</small>
          <a routerLink="/tracking/trips" class="btn btn-light btn-sm"><i class="bi bi-list me-1"></i>View All Trips</a>
        </div>
      </div>
      <div class="col-sm-6 col-xl-3">
        <div class="gps-tile tile-navy">
          <i class="bi bi-broadcast"></i>
          <div class="tile-value">{{ s().tracking.onlineDevices }}/{{ s().tracking.totalDevices }}</div>
          <div class="fw-semibold">GPS Devices</div>
          <small class="d-block mb-2">Online in the last {{ s().tracking.onlineWindowMinutes }} min</small>
          <a routerLink="/tracking/devices" class="btn btn-light btn-sm"><i class="bi bi-gear me-1"></i>Manage Devices</a>
        </div>
      </div>
      <div class="col-sm-6 col-xl-3">
        <div class="gps-tile tile-red">
          <i class="bi bi-droplet-half"></i>
          <div class="tile-value">{{ s().tracking.activeFuelSensors }}</div>
          <div class="fw-semibold">Fuel Sensors</div>
          <small class="d-block mb-2">Monitoring fuel levels</small>
          <a routerLink="/tracking/fuel-sensors" class="btn btn-light btn-sm"><i class="bi bi-bar-chart me-1"></i>View Levels</a>
        </div>
      </div>
    </div>

    <div class="border rounded mt-3">
      <div class="px-3 py-2 border-bottom fw-semibold small"><i class="bi bi-lightning-charge me-1"></i>Quick GPS Tracking Actions</div>
      <div class="row g-2 p-3">
        @for (action of actions; track action.link) {
          <div class="col-6 col-md-4 col-xl-2">
            <a [routerLink]="action.link" [queryParams]="action.queryParams" class="btn w-100 h-100 quick-action" [class]="'btn w-100 h-100 quick-action btn-outline-' + action.color">
              <i class="bi d-block mb-1" [class]="'bi d-block mb-1 bi-' + action.icon"></i>
              <strong class="d-block small">{{ action.label }}</strong>
              <small class="d-block text-muted">{{ action.hint }}</small>
            </a>
          </div>
        }
      </div>
    </div>
  `,
})
export class GpsTrackingPanelComponent {
  readonly summary = input.required<DashboardSummary>();

  protected readonly s = this.summary;
  protected readonly actions: QuickAction[] = [
    { label: 'Live Map', hint: 'Real-time tracking', icon: 'map', link: '/tracking/live', color: 'primary' },
    { label: 'Add Device', hint: 'Install new tracker', icon: 'plus-lg', link: '/tracking/devices', queryParams: { add: 1 }, color: 'success' },
    { label: 'Add Sensor', hint: 'Fuel monitoring', icon: 'droplet', link: '/tracking/fuel-sensors', queryParams: { add: 1 }, color: 'warning' },
    { label: 'Trip History', hint: 'View past routes', icon: 'clock-history', link: '/tracking/trips', color: 'info' },
    { label: 'Reports', hint: 'Analytics & export', icon: 'bar-chart', link: '/tracking/reports', color: 'danger' },
    { label: 'Full Dashboard', hint: 'Complete tracking', icon: 'speedometer2', link: '/tracking', color: 'secondary' },
  ];
}
