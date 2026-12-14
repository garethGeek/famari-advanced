import { Component, computed, input } from '@angular/core';
import { clampPercent } from '../utils/dashboard-ui';

/** Label, thin progress bar and figure (PHP "progress-bar-container" rows). */
@Component({
  selector: 'app-progress-meter',
  template: `
    <div class="mb-3">
      <div class="d-flex justify-content-between small mb-1">
        <span class="text-muted">{{ label() }}</span>
        <span class="fw-semibold">{{ text() }}</span>
      </div>
      <div class="progress" style="height: 8px" role="progressbar" [attr.aria-label]="label()"
           [attr.aria-valuenow]="width()" aria-valuemin="0" aria-valuemax="100">
        <div class="progress-bar" [class]="'progress-bar bg-' + color()" [style.width.%]="width()"></div>
      </div>
    </div>
  `,
})
export class ProgressMeterComponent {
  readonly label = input.required<string>();
  /** Bar width in percent (clamped to 0-100). */
  readonly percent = input.required<number>();
  /** Figure shown on the right. */
  readonly text = input.required<string>();
  /** Bootstrap color: success, warning, danger, info… */
  readonly color = input('primary');

  protected readonly width = computed(() => clampPercent(this.percent()));
}
