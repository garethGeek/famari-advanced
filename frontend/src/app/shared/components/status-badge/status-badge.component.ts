import { Component, computed, input } from '@angular/core';
import { humanize } from '../../pipes/humanize.pipe';
import { statusColor } from '../../utils/status-colors';

/** Colored badge for a status/enum value. Override the color with [color]. */
@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [class]="'text-bg-' + badgeColor()">{{ label() || text() }}</span>`,
})
export class StatusBadgeComponent {
  readonly status = input<string | null | undefined>('');
  readonly label = input<string>('');
  readonly color = input<string>('');
  protected readonly text = computed(() => humanize(this.status()));
  protected readonly badgeColor = computed(() => this.color() || statusColor(this.status()));
}
