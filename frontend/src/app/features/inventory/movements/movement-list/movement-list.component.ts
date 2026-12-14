import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../../core/models/api.models';
import { LookupService } from '../../../../core/services/lookup.service';
import { NotificationService } from '../../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../../shared/pipes/money.pipe';
import { PagedList } from '../../../../shared/utils/paged-list';
import { StockMovementDto } from '../../models/inventory.models';
import { StockMovementService } from '../../services/stock-movement.service';
import { MOVEMENT_TYPES, movementTypeColor, movementTypeLabel } from '../../shared/inventory-labels';

/** Stock movements list with a details dialog (PHP inventory/movements/index.blade.php). Query param ?itemId= pre-filters. */
@Component({
  selector: 'app-movement-list',
  imports: [DatePipe, RouterLink, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, ModalComponent, StatusBadgeComponent, MoneyPipe],
  templateUrl: './movement-list.component.html',
})
export class MovementListComponent implements OnInit {
  private readonly movements = inject(StockMovementService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);

  /** Query parameter: show one item's movements. */
  readonly itemId = input<string>();

  protected readonly list = new PagedList<StockMovementDto>((q) => this.movements.list(q), { sortBy: 'movementDate', direction: 'desc' });
  protected readonly items = signal<Lookup[]>([]);
  protected readonly selected = signal<StockMovementDto | null>(null);
  protected readonly types = MOVEMENT_TYPES;
  protected readonly typeColor = movementTypeColor;
  protected readonly typeLabel = movementTypeLabel;

  ngOnInit(): void {
    const itemId = this.itemId();
    if (itemId) {
      this.list.query.update((q) => ({ ...q, inventoryItemId: itemId }));
    }
    this.list.load();
    this.lookups.inventoryItems().subscribe({ next: (i) => this.items.set(i), error: (e) => this.notify.httpError(e) });
  }

  protected view(m: StockMovementDto): void {
    this.selected.set(m);
  }

  protected isSelectedItem(id: number): boolean {
    return String(this.list.query()['inventoryItemId'] ?? '') === String(id);
  }
}
