import { inject, signal } from '@angular/core';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { FinanceLookupService } from '../services/finance-lookup.service';
import { withCurrent } from './finance-form.utils';

/** The record's current related values, kept in the dropdowns on edit. */
export interface CurrentRelated {
  customerId?: number | null;
  customerName?: string | null;
  tripId?: number | null;
  orderId?: number | null;
}

/**
 * Customer / trip / order dropdown data of the income, revenue and invoice forms.
 * Create it in a component field initializer (it uses inject()).
 */
export class RelatedLookups {
  private readonly lookups = inject(LookupService);
  private readonly financeLookups = inject(FinanceLookupService);
  private readonly notify = inject(NotificationService);

  readonly customers = signal<Lookup[]>([]);
  readonly trips = signal<Lookup[]>([]);
  readonly orders = signal<Lookup[]>([]);

  load(current: CurrentRelated = {}): void {
    this.lookups.customers({ status: 'ACTIVE' }).subscribe({
      next: (list) => this.customers.set(withCurrent(list, current.customerId, current.customerName)),
      error: (e) => this.notify.httpError(e),
    });
    this.financeLookups.trips(current.tripId).subscribe({ next: (list) => this.trips.set(list), error: () => this.trips.set([]) });
    this.financeLookups.orders(current.orderId).subscribe({ next: (list) => this.orders.set(list), error: () => this.orders.set([]) });
  }
}
