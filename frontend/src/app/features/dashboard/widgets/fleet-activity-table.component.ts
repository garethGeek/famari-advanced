import { Component, input } from '@angular/core';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { VehicleActivity } from '../models/dashboard.models';
import { VEHICLE_ACTIVITY_COLORS, timeAgo } from '../utils/dashboard-ui';

/** Fleet activity table: vehicle, driver of the latest trip, derived status, last activity (PHP vehicle_activities). */
@Component({
  selector: 'app-fleet-activity-table',
  imports: [StatusBadgeComponent],
  template: `
    @if (rows().length) {
      <div class="table-responsive">
        <table class="table table-hover table-sm mb-0">
          <thead>
            <tr>
              <th style="width: 1%">#</th>
              <th>Vehicle</th>
              <th>Driver</th>
              <th>Status</th>
              <th>Activity</th>
            </tr>
          </thead>
          <tbody>
            @for (row of rows(); track row.vehicleId; let i = $index) {
              <tr>
                <td class="text-muted">{{ i + 1 }}.</td>
                <td>
                  <span class="fw-semibold">{{ row.registrationNumber }}</span>
                  @if (row.maintenanceDue) {
                    <i class="bi bi-exclamation-triangle-fill text-warning ms-1" title="Insurance, fitness or registration expires soon"
                       aria-label="Maintenance due"></i>
                  }
                  <div class="small text-muted">{{ row.vehicleName }}</div>
                </td>
                <td>{{ row.driverName || 'Unassigned' }}</td>
                <td><app-status-badge [status]="row.status" [color]="colors[row.status]" /></td>
                <td class="small text-muted">{{ row.lastActivityAt ? ago(row.lastActivityAt) : 'No recent activity' }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <p class="text-center text-muted small py-4 mb-0">No vehicle activities found</p>
    }
  `,
})
export class FleetActivityTableComponent {
  readonly rows = input.required<VehicleActivity[]>();

  protected readonly colors = VEHICLE_ACTIVITY_COLORS;
  protected readonly ago = timeAgo;
}
