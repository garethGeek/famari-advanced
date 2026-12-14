import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../../core/services/confirm.service';
import { NotificationService } from '../../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../../shared/pipes/money.pipe';
import { PagedList } from '../../../../shared/utils/paged-list';
import { InventoryItemDto, InventoryStatsDto } from '../../models/inventory.models';
import { InventoryItemService } from '../../services/inventory-item.service';
import { ITEM_STATUSES, STOCK_LEVELS, itemStatusColor, stockLevelColor } from '../../shared/inventory-labels';

/** Inventory items list (PHP inventory/items/index.blade.php). */
@Component({
  selector: 'app-item-list',
  imports: [RouterLink, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, StatCardComponent, StatusBadgeComponent, MoneyPipe],
  templateUrl: './item-list.component.html',
})
export class ItemListComponent implements OnInit {
  private readonly items = inject(InventoryItemService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<InventoryItemDto>((q) => this.items.list(q), { sortBy: 'name', direction: 'asc' });
  protected readonly stats = signal<InventoryStatsDto | null>(null);
  protected readonly categories = signal<string[]>([]);

  protected readonly statuses = ITEM_STATUSES;
  protected readonly stockLevels = STOCK_LEVELS;
  protected readonly statusColor = itemStatusColor;
  protected readonly levelColor = stockLevelColor;

  ngOnInit(): void {
    this.list.load();
    this.loadStats();
    this.items.categories().subscribe({ next: (c) => this.categories.set(c), error: (e) => this.notify.httpError(e) });
  }

  protected async remove(item: InventoryItemDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete item',
      message: `Delete ${item.name} (${item.sku})? Its stock movement history is deleted too and this cannot be undone. To keep the history, set the item to Inactive instead.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.items.delete(item.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadStats();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadStats(): void {
    this.items.stats().subscribe({ next: (s) => this.stats.set(s), error: (e) => this.notify.httpError(e) });
  }
}
