import { Component, input } from '@angular/core';

/** KPI tile: label, value, optional icon and footnote. */
@Component({
  selector: 'app-stat-card',
  template: `
    <div class="card h-100 stat-card">
      <div class="card-body d-flex align-items-center gap-3">
        @if (icon()) {
          <div class="stat-icon rounded-3 d-flex align-items-center justify-content-center" [class]="'stat-icon rounded-3 d-flex align-items-center justify-content-center text-bg-' + color()">
            <i class="bi" [class]="'bi bi-' + icon()"></i>
          </div>
        }
        <div class="min-w-0">
          <div class="text-muted small text-truncate">{{ label() }}</div>
          <div class="fs-5 fw-semibold text-truncate">{{ value() }}</div>
          @if (note()) {
            <div class="small text-muted text-truncate">{{ note() }}</div>
          }
        </div>
      </div>
    </div>
  `,
})
export class StatCardComponent {
  readonly label = input.required<string>();
  readonly value = input<string | number | null>('');
  readonly icon = input('');
  readonly color = input('primary');
  readonly note = input('');
}
