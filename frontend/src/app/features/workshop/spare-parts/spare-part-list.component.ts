import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, SlicePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { PART_CATEGORIES, PART_STATUSES, STOCK_LEVELS, optionLabel } from '../models/maintenance-options';
import { SparePartDto, SparePartStats } from '../models/spare-part.models';
import { SparePartService } from '../services/spare-part.service';
import { StockAdjustModalComponent } from './stock-adjust-modal.component';

/** PHP workshop/parts/index.blade.php (filters, stats, view / update stock / edit). */
@Component({
  selector: 'app-spare-part-list',
  imports: [
    DatePipe,
    SlicePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatCardComponent,
    StatusBadgeComponent,
    ModalComponent,
    MoneyPipe,
    StockAdjustModalComponent,
  ],
  templateUrl: './spare-part-list.component.html',
})
export class SparePartListComponent implements OnInit {
  private readonly spareParts = inject(SparePartService);
  private readonly notify = inject(NotificationService);

  protected readonly list = new PagedList<SparePartDto>((q) => this.spareParts.list(q), {
    sortBy: 'name',
    direction: 'asc',
  });
  protected readonly stats = signal<SparePartStats | null>(null);
  protected readonly viewing = signal<SparePartDto | null>(null);
  protected readonly adjusting = signal<SparePartDto | null>(null);
  protected readonly categories = PART_CATEGORIES;
  protected readonly stockLevels = STOCK_LEVELS;
  protected readonly statuses = PART_STATUSES;
  protected readonly categoryLabel = (value: string) => optionLabel(PART_CATEGORIES, value);

  ngOnInit(): void {
    this.list.load();
    this.loadStats();
  }

  /** "Clear Filters" of the PHP page. */
  protected clearFilters(search: HTMLInputElement, category: HTMLSelectElement, stock: HTMLSelectElement, status: HTMLSelectElement): void {
    search.value = '';
    category.value = '';
    stock.value = '';
    status.value = '';
    this.list.patch({ search: undefined, category: undefined, stockStatus: undefined, status: undefined, page: 0 });
  }

  protected stockColor(p: SparePartDto): string {
    return p.stockStatus === 'OUT_OF_STOCK' ? 'danger' : p.stockStatus === 'LOW_STOCK' ? 'warning' : 'success';
  }

  protected stockAdjusted(): void {
    this.adjusting.set(null);
    this.list.load();
    this.loadStats();
  }

  private loadStats(): void {
    this.spareParts.stats().subscribe({
      next: (s) => this.stats.set(s),
      error: (err) => this.notify.httpError(err, 'Could not load the summary.'),
    });
  }
}
