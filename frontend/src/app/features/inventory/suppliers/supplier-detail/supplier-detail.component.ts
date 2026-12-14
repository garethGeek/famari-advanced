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
import { InventoryItemDto, SupplierDto } from '../../models/inventory.models';
import { InventoryItemService } from '../../services/inventory-item.service';
import { SupplierService } from '../../services/supplier.service';
import { stockLevelColor } from '../../shared/inventory-labels';

/** Supplier details with the items it supplies (PHP inventory/suppliers/show.blade.php). */
@Component({
  selector: 'app-supplier-detail',
  imports: [DatePipe, RouterLink, PageHeaderComponent, LoadingComponent, EmptyStateComponent, StatusBadgeComponent, MoneyPipe],
  templateUrl: './supplier-detail.component.html',
})
export class SupplierDetailComponent implements OnInit {
  private readonly suppliers = inject(SupplierService);
  private readonly items = inject(InventoryItemService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly supplier = signal<SupplierDto | null>(null);
  protected readonly supplied = signal<InventoryItemDto[]>([]);
  protected readonly loading = signal(true);
  protected readonly loadingItems = signal(true);
  protected readonly levelColor = stockLevelColor;

  ngOnInit(): void {
    this.suppliers.get(this.id()).subscribe({
      next: (s) => {
        this.supplier.set(s);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the supplier.');
        this.router.navigate(['/inventory/suppliers']);
      },
    });
    this.items.list({ supplierId: this.id(), size: 50, sortBy: 'name', direction: 'asc' }).subscribe({
      next: (page) => {
        this.supplied.set(page.data ?? []);
        this.loadingItems.set(false);
      },
      error: (err) => {
        this.loadingItems.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(): Promise<void> {
    const s = this.supplier();
    if (!s) {
      return;
    }
    if (s.itemCount) {
      this.notify.warning(`${s.name} supplies ${s.itemCount} item(s) and cannot be deleted. Mark it inactive instead.`);
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete supplier',
      message: `Delete ${s.name}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.suppliers.delete(s.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/inventory/suppliers']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
