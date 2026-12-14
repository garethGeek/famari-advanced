import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../../core/services/confirm.service';
import { NotificationService } from '../../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../../shared/pipes/money.pipe';
import { InventoryItemDto, StockMovementDto } from '../../models/inventory.models';
import { InventoryItemService } from '../../services/inventory-item.service';
import { StockMovementService } from '../../services/stock-movement.service';
import { itemStatusColor, movementTypeColor, movementTypeLabel, stockLevelColor } from '../../shared/inventory-labels';

/** Item details with its latest stock movements (PHP inventory/items/show.blade.php). */
@Component({
  selector: 'app-item-detail',
  imports: [DatePipe, RouterLink, PageHeaderComponent, LoadingComponent, EmptyStateComponent, StatusBadgeComponent, MoneyPipe],
  templateUrl: './item-detail.component.html',
})
export class ItemDetailComponent implements OnInit {
  private readonly items = inject(InventoryItemService);
  private readonly movements = inject(StockMovementService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly item = signal<InventoryItemDto | null>(null);
  protected readonly recent = signal<StockMovementDto[]>([]);
  protected readonly recentTotal = signal(0);
  protected readonly loading = signal(true);
  protected readonly loadingMovements = signal(true);

  protected readonly statusColor = itemStatusColor;
  protected readonly levelColor = stockLevelColor;
  protected readonly typeColor = movementTypeColor;
  protected readonly typeLabel = movementTypeLabel;

  ngOnInit(): void {
    this.items.get(this.id()).subscribe({
      next: (item) => {
        this.item.set(item);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the item.');
        this.router.navigate(['/inventory/items']);
      },
    });
    this.movements.list({ inventoryItemId: this.id(), size: 10, sortBy: 'movementDate', direction: 'desc' }).subscribe({
      next: (page) => {
        this.recent.set(page.data ?? []);
        this.recentTotal.set(page.totalElements);
        this.loadingMovements.set(false);
      },
      error: (err) => {
        this.loadingMovements.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(): Promise<void> {
    const item = this.item();
    if (!item) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete item',
      message: `Delete ${item.name} (${item.sku})? Its ${this.recentTotal()} stock movement(s) are deleted too and this cannot be undone. To keep the history, set the item to Inactive instead.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.items.delete(item.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/inventory/items']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
