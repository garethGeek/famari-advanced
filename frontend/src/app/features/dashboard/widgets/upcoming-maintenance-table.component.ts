import { Component, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { UpcomingMaintenance } from '../models/dashboard.models';

/** "Upcoming Maintenance (Next 30 Days)" table (PHP upcoming_maintenance). Rows due within 7 days are highlighted. */
@Component({
  selector: 'app-upcoming-maintenance-table',
  imports: [DatePipe, StatusBadgeComponent, EmptyStateComponent],
  template: `
    @if (rows().length) {
      <div class="table-responsive">
        <table class="table table-striped table-hover mb-0">
          <thead>
            <tr>
              <th>Vehicle</th>
              <th>Service Type</th>
              <th>Due Date</th>
              <th>Days Until Due</th>
              <th>Priority</th>
              <th>Type</th>
            </tr>
          </thead>
          <tbody>
            @for (row of rows(); track row.source + '-' + row.id) {
              <tr [class.table-danger]="row.daysUntil <= 7">
                <td>
                  <strong>{{ row.vehicleRegistration }}</strong>
                  <div class="small text-muted">{{ row.vehicleName }}</div>
                </td>
                <td>{{ row.serviceType }}</td>
                <td class="text-nowrap">{{ row.dueDate | date: 'MMM d, y' }}</td>
                <td>
                  <span class="badge" [class]="'badge text-bg-' + daysColor(row.daysUntil)">
                    {{ row.daysUntil === 0 ? 'Today' : row.daysUntil + (row.daysUntil === 1 ? ' day' : ' days') }}
                  </span>
                </td>
                <td><app-status-badge [status]="row.priority" [color]="priorityColor(row.priority)" /></td>
                <td>
                  @if (row.source === 'SCHEDULED') {
                    <span class="badge text-bg-info">Scheduled</span>
                  } @else {
                    <span class="badge text-bg-success">Maintenance Record</span>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <app-empty-state icon="check-circle" message="No upcoming maintenance. All vehicles are on schedule!" />
    }
  `,
})
export class UpcomingMaintenanceTableComponent {
  readonly rows = input.required<UpcomingMaintenance[]>();

  protected daysColor(days: number): string {
    return days <= 7 ? 'danger' : days <= 14 ? 'warning' : 'info';
  }

  protected priorityColor(priority: string): string {
    return priority === 'URGENT' ? 'danger' : priority === 'HIGH' ? 'warning' : 'secondary';
  }
}
