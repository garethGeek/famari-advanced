import { Component, input } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  template: `
    <div class="text-center text-muted py-5">
      <i class="bi fs-1 d-block mb-2" [class]="'bi fs-1 d-block mb-2 bi-' + icon()"></i>
      <p class="mb-2">{{ message() }}</p>
      <ng-content />
    </div>
  `,
})
export class EmptyStateComponent {
  readonly message = input('No records found.');
  readonly icon = input('inbox');
}
