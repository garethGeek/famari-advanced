import { Component, input } from '@angular/core';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { RecentActivity, RecentActivityType } from '../models/dashboard.models';
import { ACTIVITY_ICONS, activityColor, timeAgo } from '../utils/dashboard-ui';

/** Recent activities feed: trips, employees, vehicles, customers, maintenance requests of the last 7 days. */
@Component({
  selector: 'app-recent-activities',
  imports: [MoneyPipe],
  template: `
    <ul class="list-unstyled mb-0">
      @for (item of items(); track item.type + '-' + item.referenceId) {
        <li class="d-flex gap-2 py-2 border-bottom">
          <span class="badge rounded-pill align-self-start" [class]="'badge rounded-pill align-self-start text-bg-' + color(item)">
            <i class="bi" [class]="'bi bi-' + icon(item.type)"></i>
          </span>
          <div class="min-w-0 small">
            <strong>{{ item.title }}</strong> - {{ item.description }}
            @if (item.amount) {
              ({{ item.amount | money: 'TZS' : 0 }})
            }
            <div class="text-muted">{{ ago(item.occurredAt) }}</div>
          </div>
        </li>
      } @empty {
        <li class="d-flex gap-2 py-2">
          <span class="badge rounded-pill text-bg-info align-self-start"><i class="bi bi-check-circle"></i></span>
          <div class="small">
            <strong>Welcome to FAMARI</strong> - Dashboard is ready for your business data
            <div class="text-muted">Start by adding vehicles, drivers, and customers</div>
          </div>
        </li>
      }
    </ul>
  `,
})
export class RecentActivitiesComponent {
  readonly items = input.required<RecentActivity[]>();

  protected readonly ago = timeAgo;

  protected icon(type: RecentActivityType): string {
    return ACTIVITY_ICONS[type] ?? 'info-circle';
  }

  protected color(item: RecentActivity): string {
    return activityColor(item.type, item.status);
  }
}
