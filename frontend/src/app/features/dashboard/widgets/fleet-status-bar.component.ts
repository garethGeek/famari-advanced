import { Component, computed, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { humanize } from '../../../shared/pipes/humanize.pipe';
import { StatusCount } from '../models/dashboard.models';
import { VEHICLE_STATUS_HEX } from '../utils/dashboard-ui';

interface Segment {
  status: string;
  label: string;
  count: number;
  share: number;
  color: string;
  ink: string;
}

/**
 * Vehicles by status (PHP vehicles_by_status, computed but never shown there) as one segmented bar:
 * each status its own block with its count when it fits, plus a legend with names, counts and shares.
 */
@Component({
  selector: 'app-fleet-status-bar',
  imports: [DecimalPipe],
  styles: `
    .segments { display: flex; gap: 2px; height: 32px; }
    .segment {
      display: flex; align-items: center; justify-content: center;
      font-size: 0.8rem; font-weight: 600; min-width: 4px; overflow: hidden;
    }
    .segment:first-child { border-top-left-radius: 4px; border-bottom-left-radius: 4px; }
    .segment:last-child { border-top-right-radius: 4px; border-bottom-right-radius: 4px; }
    .swatch { width: 10px; height: 10px; border-radius: 2px; flex-shrink: 0; }
  `,
  template: `
    @if (total() > 0) {
      <div class="segments" role="img" [attr.aria-label]="ariaLabel()">
        @for (seg of segments(); track seg.status) {
          <div class="segment" [style.flex-grow]="seg.count" [style.background]="seg.color" [style.color]="seg.ink"
               [title]="seg.label + ': ' + seg.count">
            @if (seg.share >= 8) {
              {{ seg.count }}
            }
          </div>
        }
      </div>
      <ul class="list-unstyled small mt-3 mb-0">
        @for (seg of legend(); track seg.status) {
          <li class="d-flex align-items-center gap-2 py-1">
            <span class="swatch" [style.background]="seg.color"></span>
            <span class="flex-grow-1">{{ seg.label }}</span>
            <span class="fw-semibold">{{ seg.count }}</span>
            <span class="text-muted" style="width: 3.5rem; text-align: right">{{ seg.share | number: '1.0-0' }}%</span>
          </li>
        }
      </ul>
    } @else {
      <p class="text-center text-muted small py-4 mb-0">No vehicles registered yet.</p>
    }
  `,
})
export class FleetStatusBarComponent {
  readonly counts = input.required<StatusCount[]>();

  protected readonly total = computed(() => this.counts().reduce((sum, c) => sum + c.count, 0));

  /** All statuses in their fixed order (for the legend, zero counts included). */
  protected readonly legend = computed<Segment[]>(() => {
    const total = this.total();
    return this.counts().map((c) => ({
      status: c.status,
      label: humanize(c.status),
      count: c.count,
      share: total > 0 ? (c.count / total) * 100 : 0,
      color: VEHICLE_STATUS_HEX[c.status] ?? '#666666',
      // Dark ink on the yellow warning fill, white elsewhere.
      ink: c.status === 'MAINTENANCE' ? '#0b0b0b' : '#ffffff',
    }));
  });

  /** Only statuses that have vehicles get a block. */
  protected readonly segments = computed(() => this.legend().filter((s) => s.count > 0));

  protected readonly ariaLabel = computed(() =>
    'Vehicles by status: ' + this.legend().map((s) => `${s.label} ${s.count}`).join(', '),
  );
}
