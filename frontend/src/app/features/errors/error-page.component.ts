import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

/** 403 / 404 page. route data: { code: 404 } */
@Component({
  selector: 'app-error-page',
  imports: [RouterLink],
  template: `
    <div class="text-center py-5">
      <div class="display-3 fw-bold text-muted">{{ code }}</div>
      <p class="lead">{{ code === 403 ? 'You do not have access to this page.' : 'Page not found.' }}</p>
      <a routerLink="/dashboard" class="btn btn-primary">Back to dashboard</a>
    </div>
  `,
})
export class ErrorPageComponent {
  protected readonly code: number = inject(ActivatedRoute).snapshot.data['code'] ?? 404;
}
