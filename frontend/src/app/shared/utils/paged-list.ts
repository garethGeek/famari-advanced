import { DestroyRef, inject, signal } from '@angular/core';
import { Observable, Subject, Subscription, debounceTime } from 'rxjs';
import { PageQuery, PageResponse } from '../../core/models/api.models';
import { NotificationService } from '../../core/services/notification.service';

/**
 * State for a paged table. Create it in a component field initializer (it uses inject()).
 *
 *   readonly list = new PagedList<VehicleDto>((q) => this.vehicles.list(q), { sortBy: 'plateNumber', direction: 'asc' });
 *   ngOnInit() { this.list.load(); }
 *   // template: list.items(), list.loading(), list.page(), (pageChange)="list.goTo($event)",
 *   //           (input)="list.search($any($event.target).value)", list.setFilter('status', value)
 */
export class PagedList<T> {
  private readonly notify = inject(NotificationService);
  private readonly searchInput = new Subject<string>();
  private request?: Subscription;

  readonly items = signal<T[]>([]);
  readonly loading = signal(false);
  readonly page = signal<PageResponse<T> | null>(null);
  readonly query = signal<PageQuery>({ page: 0, size: 20 });

  constructor(
    private readonly loader: (query: PageQuery) => Observable<PageResponse<T>>,
    initial: PageQuery = {},
  ) {
    this.query.set({ page: 0, size: 20, ...initial });
    const sub = this.searchInput.pipe(debounceTime(350)).subscribe((term) => this.patch({ search: term, page: 0 }));
    inject(DestroyRef).onDestroy(() => {
      sub.unsubscribe();
      this.request?.unsubscribe();
    });
  }

  load(): void {
    this.request?.unsubscribe();
    this.loading.set(true);
    this.request = this.loader(this.query()).subscribe({
      next: (res) => {
        this.page.set(res);
        this.items.set(res.data ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the list.');
      },
    });
  }

  /** Debounced text search. */
  search(term: string): void {
    this.searchInput.next(term);
  }

  goTo(page: number): void {
    this.patch({ page });
  }

  setFilter(key: string, value: string | number | boolean | null | undefined): void {
    this.patch({ [key]: value === '' ? undefined : value, page: 0 });
  }

  sort(sortBy: string): void {
    const q = this.query();
    const direction = q.sortBy === sortBy && q.direction === 'asc' ? 'desc' : 'asc';
    this.patch({ sortBy, direction });
  }

  patch(changes: PageQuery): void {
    this.query.update((q) => ({ ...q, ...changes }));
    this.load();
  }

  /** Row number for the first column (1-based across pages). */
  rowNumber(index: number): number {
    const q = this.query();
    return (q.page ?? 0) * (q.size ?? 20) + index + 1;
  }
}
