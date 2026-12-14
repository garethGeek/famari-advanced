import { Component, input } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Lookup } from '../../../core/models/api.models';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';

/** Customer, trip and order selects of the income, revenue and invoice forms. */
@Component({
  selector: 'app-finance-related-fields',
  imports: [ReactiveFormsModule, FieldErrorComponent],
  template: `
    <div class="row g-3">
      <div class="col-md-4">
        <label class="form-label" [class.required]="customerRequired()" for="rf-customer"><i class="bi bi-person me-1"></i>Customer</label>
        <select id="rf-customer" class="form-select" [formControl]="customerControl()">
          <option [ngValue]="null">{{ customerRequired() ? 'Select Customer' : 'Select Customer (Optional)' }}</option>
          @for (c of customers(); track c.id) {
            <option [ngValue]="c.id">{{ c.name }}</option>
          }
        </select>
        <app-field-error [control]="customerControl()" label="Customer" [server]="serverErrors()['customerId']" [tick]="tick()" />
      </div>
      <div class="col-md-4">
        <label class="form-label" for="rf-trip"><i class="bi bi-signpost-split me-1"></i>Related Trip</label>
        <select id="rf-trip" class="form-select" [formControl]="tripControl()">
          <option [ngValue]="null">Select Trip (Optional)</option>
          @for (t of trips(); track t.id) {
            <option [ngValue]="t.id">{{ t.name }}</option>
          }
        </select>
        <div class="form-text">Completed trips</div>
        <app-field-error [control]="tripControl()" label="Trip" [server]="serverErrors()['tripId']" [tick]="tick()" />
      </div>
      <div class="col-md-4">
        <label class="form-label" for="rf-order"><i class="bi bi-box-seam me-1"></i>Related Order</label>
        <select id="rf-order" class="form-select" [formControl]="orderControl()">
          <option [ngValue]="null">Select Order (Optional)</option>
          @for (o of orders(); track o.id) {
            <option [ngValue]="o.id">{{ o.name }}</option>
          }
        </select>
        <div class="form-text">Completed orders</div>
        <app-field-error [control]="orderControl()" label="Order" [server]="serverErrors()['orderId']" [tick]="tick()" />
      </div>
    </div>
  `,
})
export class RelatedFieldsComponent {
  readonly customerControl = input.required<FormControl<number | null>>();
  readonly tripControl = input.required<FormControl<number | null>>();
  readonly orderControl = input.required<FormControl<number | null>>();
  readonly customers = input<Lookup[]>([]);
  readonly trips = input<Lookup[]>([]);
  readonly orders = input<Lookup[]>([]);
  readonly customerRequired = input(false);
  readonly serverErrors = input<Record<string, string>>({});
  readonly tick = input(0);
}
