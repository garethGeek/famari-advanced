import { Component, input } from '@angular/core';

/** Overdue / Due soon / "N days" label of a next service date (PHP maintenance index and show). */
@Component({
  selector: 'app-next-service-badge',
  template: `
    @if (overdue()) {
      <span class="badge text-bg-danger">Overdue</span>
    } @else if (days() !== null && days()! <= 7) {
      <span class="badge text-bg-warning">{{ long() ? 'Due in ' + days() + ' days' : 'Due Soon' }}</span>
    } @else if (days() !== null && days()! <= 30) {
      <span class="badge text-bg-info">{{ long() ? 'Due in ' + days() + ' days' : days() + ' days' }}</span>
    }
  `,
})
export class NextServiceBadgeComponent {
  readonly overdue = input(false);
  readonly days = input<number | null>(null);
  /** "Due in N days" wording of the detail page. */
  readonly long = input(false);
}
