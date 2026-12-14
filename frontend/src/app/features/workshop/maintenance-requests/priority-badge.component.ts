import { Component, computed, input } from '@angular/core';

/** Priority label with the PHP colours (low secondary, medium info, high warning, urgent danger). */
@Component({
  selector: 'app-priority-badge',
  template: `<span class="badge" [class]="'text-bg-' + color()">{{ label() }}</span>`,
})
export class PriorityBadgeComponent {
  readonly priority = input<string | null | undefined>('');

  protected readonly color = computed(() => {
    switch (this.priority()) {
      case 'URGENT':
        return 'danger';
      case 'HIGH':
        return 'warning';
      case 'MEDIUM':
      case 'NORMAL':
        return 'info';
      default:
        return 'secondary';
    }
  });

  protected readonly label = computed(() => {
    const p = this.priority() ?? '';
    return p ? p.charAt(0) + p.slice(1).toLowerCase() : '';
  });
}
