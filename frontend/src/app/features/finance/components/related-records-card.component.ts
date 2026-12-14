import { Component, computed, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { CustomerSummary, OrderSummary, TripSummary } from '../models/finance-common.models';

/** "Related Records" card of the income, revenue and invoice detail pages. */
@Component({
  selector: 'app-finance-related-records',
  imports: [DatePipe, StatusBadgeComponent],
  template: `
    <div class="card mb-3">
      <div class="card-header fw-semibold"><i class="bi bi-link-45deg me-1"></i>{{ title() }}</div>
      <div class="card-body">
        @if (!hasAny()) {
          <p class="text-muted mb-0">No related customer, trip or order.</p>
        }
        @if (customer(); as c) {
          <div class="mb-3">
            <div class="small text-muted">Customer</div>
            <div class="fw-semibold">{{ c.name }}</div>
            @if (c.email) { <div class="small"><i class="bi bi-envelope me-1"></i>{{ c.email }}</div> }
            @if (c.phone) { <div class="small"><i class="bi bi-telephone me-1"></i>{{ c.phone }}</div> }
            @if (c.address || c.city) {
              <div class="small text-muted">{{ c.address }}{{ c.address && c.city ? ', ' : '' }}{{ c.city }}</div>
            }
          </div>
        }
        @if (trip(); as t) {
          <div class="mb-3">
            <div class="small text-muted">Trip</div>
            <div class="fw-semibold">{{ t.label }}</div>
            @if (t.departureTime) { <div class="small">{{ t.departureTime | date: 'mediumDate' }}</div> }
            @if (t.status) { <app-status-badge [status]="t.status" /> }
          </div>
        }
        @if (order(); as o) {
          <div>
            <div class="small text-muted">Order</div>
            <div class="fw-semibold">#{{ o.orderNumber }}</div>
            @if (o.status) { <app-status-badge [status]="o.status" /> }
          </div>
        }
      </div>
    </div>
  `,
})
export class RelatedRecordsCardComponent {
  readonly title = input('Related Records');
  readonly customer = input<CustomerSummary | null | undefined>(null);
  readonly trip = input<TripSummary | null | undefined>(null);
  readonly order = input<OrderSummary | null | undefined>(null);
  protected readonly hasAny = computed(() => !!(this.customer() || this.trip() || this.order()));
}
