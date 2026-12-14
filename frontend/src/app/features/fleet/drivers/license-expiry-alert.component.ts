import { Component, input, output, signal } from '@angular/core';
import { LicenseExpiryAlert } from '../models/driver.models';

/** PHP partial fleet/alerts/license_expiry: warning banner on the drivers page. */
@Component({
  selector: 'app-license-expiry-alert',
  template: `
    @if (alert(); as a) {
      @if (a.expiringSoon > 0 && !dismissed()) {
        <div class="alert alert-warning alert-dismissible d-flex align-items-start gap-2 mb-3" role="alert">
          <i class="bi bi-exclamation-triangle-fill mt-1"></i>
          <div>
            <strong>License Expiry Alert!</strong>
            {{ a.expiringSoon }} driver license(s) will expire within the next {{ a.days }} days@if (a.expired > 0) {<span> ({{ a.expired }} already expired)</span>}.
            <button type="button" class="btn btn-link alert-link p-0 align-baseline" (click)="viewDetails.emit()">View Details</button>
          </div>
          <button type="button" class="btn-close" aria-label="Close" (click)="dismissed.set(true)"></button>
        </div>
      }
    }
  `,
})
export class LicenseExpiryAlertComponent {
  readonly alert = input<LicenseExpiryAlert | null>(null);
  /** "View Details": the drivers list filters on licences expiring soon. */
  readonly viewDetails = output<void>();
  protected readonly dismissed = signal(false);
}
