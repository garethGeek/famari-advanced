import { Component, input } from '@angular/core';

@Component({
  selector: 'app-loading',
  template: `
    <div class="d-flex align-items-center justify-content-center gap-2 text-muted py-4">
      <div class="spinner-border spinner-border-sm" role="status"></div>
      <span>{{ text() }}</span>
    </div>
  `,
})
export class LoadingComponent {
  readonly text = input('Loading…');
}
