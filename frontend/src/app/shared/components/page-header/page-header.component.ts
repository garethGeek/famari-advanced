import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

export interface Breadcrumb {
  label: string;
  link?: string | unknown[];
}

/** Page title with breadcrumbs. Put action buttons inside the tag. */
@Component({
  selector: 'app-page-header',
  imports: [RouterLink],
  template: `
    <div class="page-header d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
      <div>
        <h1 class="h4 mb-1">{{ title() }}</h1>
        @if (subtitle()) {
          <p class="text-muted small mb-1">{{ subtitle() }}</p>
        }
        @if (breadcrumbs().length) {
          <nav aria-label="breadcrumb">
            <ol class="breadcrumb small mb-0">
              <li class="breadcrumb-item"><a routerLink="/dashboard">Home</a></li>
              @for (b of breadcrumbs(); track $index; let last = $last) {
                @if (b.link && !last) {
                  <li class="breadcrumb-item"><a [routerLink]="b.link">{{ b.label }}</a></li>
                } @else {
                  <li class="breadcrumb-item active" aria-current="page">{{ b.label }}</li>
                }
              }
            </ol>
          </nav>
        }
      </div>
      <div class="d-flex flex-wrap gap-2"><ng-content /></div>
    </div>
  `,
})
export class PageHeaderComponent {
  readonly title = input.required<string>();
  readonly subtitle = input<string>('');
  readonly breadcrumbs = input<Breadcrumb[]>([]);
}
