import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../../core/services/confirm.service';
import { NotificationService } from '../../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../../shared/components/status-badge/status-badge.component';
import { PagedList } from '../../../../shared/utils/paged-list';
import { SupplierDto } from '../../models/inventory.models';
import { SupplierService } from '../../services/supplier.service';
import { SUPPLIER_STATUSES } from '../../shared/inventory-labels';

/** Suppliers list (PHP inventory/suppliers/index.blade.php). */
@Component({
  selector: 'app-supplier-list',
  imports: [RouterLink, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, StatusBadgeComponent],
  templateUrl: './supplier-list.component.html',
})
export class SupplierListComponent implements OnInit {
  private readonly suppliers = inject(SupplierService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<SupplierDto>((q) => this.suppliers.list(q), { sortBy: 'name', direction: 'asc' });
  protected readonly statuses = SUPPLIER_STATUSES;

  ngOnInit(): void {
    this.list.load();
  }

  protected async remove(supplier: SupplierDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete supplier',
      message: `Delete ${supplier.name}? This cannot be undone. A supplier that is linked to items or bills cannot be deleted; mark it inactive instead.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.suppliers.delete(supplier.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
