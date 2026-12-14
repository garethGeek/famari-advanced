import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { PageHeaderComponent } from '../page-header/page-header.component';

/** Shown for screens that are not built yet. route data: { title: '...', note: '...' } */
@Component({
  selector: 'app-placeholder-page',
  imports: [PageHeaderComponent],
  template: `
    <app-page-header [title]="title" />
    <div class="card">
      <div class="card-body text-center text-muted py-5">
        <i class="bi bi-hourglass-split fs-1 d-block mb-2"></i>
        <p class="mb-0">{{ note }}</p>
      </div>
    </div>
  `,
})
export class PlaceholderPageComponent {
  private readonly data = inject(ActivatedRoute).snapshot.data;
  protected readonly title: string = this.data['title'] ?? 'Coming soon';
  protected readonly note: string = this.data['note'] ?? 'This screen is not available yet.';
}
