import { Component, input, output } from '@angular/core';

/** Inline "could not load" message with a retry button, so one failing widget never blanks the page. */
@Component({
  selector: 'app-widget-error',
  template: `
    <div class="text-center text-muted py-4">
      <i class="bi bi-exclamation-circle fs-4 d-block mb-2"></i>
      <p class="small mb-2">{{ message() }}</p>
      <button type="button" class="btn btn-sm btn-outline-secondary" (click)="retry.emit()">
        <i class="bi bi-arrow-clockwise me-1"></i>Retry
      </button>
    </div>
  `,
})
export class WidgetErrorComponent {
  readonly message = input('Could not load this section.');
  readonly retry = output<void>();
}
