import { Component, computed, input, output } from '@angular/core';
import { PageResponse } from '../../../core/models/api.models';

/** Pager for a PageResponse. pageChange emits the zero-based page. */
@Component({
  selector: 'app-pagination',
  template: `
    @if (page(); as p) {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 small">
        <span class="text-muted">
          @if (p.totalElements > 0) {
            Showing {{ from() }}–{{ to() }} of {{ p.totalElements }}
          } @else {
            No records
          }
        </span>
        @if (p.totalPages > 1) {
          <nav aria-label="Pages">
            <ul class="pagination pagination-sm mb-0">
              <li class="page-item" [class.disabled]="!p.hasPrevious">
                <button type="button" class="page-link" (click)="go(p.pageNumber - 1)" aria-label="Previous">&laquo;</button>
              </li>
              @for (n of pages(); track n) {
                @if (n < 0) {
                  <li class="page-item disabled"><span class="page-link">…</span></li>
                } @else {
                  <li class="page-item" [class.active]="n === p.pageNumber">
                    <button type="button" class="page-link" (click)="go(n)">{{ n + 1 }}</button>
                  </li>
                }
              }
              <li class="page-item" [class.disabled]="!p.hasNext">
                <button type="button" class="page-link" (click)="go(p.pageNumber + 1)" aria-label="Next">&raquo;</button>
              </li>
            </ul>
          </nav>
        }
      </div>
    }
  `,
})
export class PaginationComponent {
  readonly page = input<PageResponse<unknown> | null>(null);
  readonly pageChange = output<number>();

  protected readonly from = computed(() => {
    const p = this.page();
    return p ? p.pageNumber * p.pageSize + 1 : 0;
  });
  protected readonly to = computed(() => {
    const p = this.page();
    return p ? Math.min((p.pageNumber + 1) * p.pageSize, p.totalElements) : 0;
  });

  /** Page numbers with -1 for gaps: 0 1 … 5 6 7 … 19 */
  protected readonly pages = computed(() => {
    const p = this.page();
    if (!p) {
      return [];
    }
    const total = p.totalPages;
    const current = p.pageNumber;
    const out: number[] = [];
    for (let i = 0; i < total; i++) {
      if (i === 0 || i === total - 1 || Math.abs(i - current) <= 2) {
        out.push(i);
      } else if (out[out.length - 1] !== -1) {
        out.push(-1);
      }
    }
    return out;
  });

  protected go(n: number): void {
    const p = this.page();
    if (p && n >= 0 && n < p.totalPages && n !== p.pageNumber) {
      this.pageChange.emit(n);
    }
  }
}
