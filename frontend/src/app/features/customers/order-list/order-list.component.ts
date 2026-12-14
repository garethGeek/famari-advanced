import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { CustomerOrderDto, ORDER_STATUSES } from '../models/order.models';
import { CustomerOrderService } from '../services/customer-order.service';

/**
 * PHP customers/orders/index.blade.php. The PHP create/show/edit order views do not exist,
 * so this list has no New/View/Edit actions (the API supports them).
 */
@Component({
  selector: 'app-order-list',
  imports: [
    DatePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    HumanizePipe,
    MoneyPipe,
  ],
  templateUrl: './order-list.component.html',
})
export class OrderListComponent implements OnInit {
  private readonly orders = inject(CustomerOrderService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly statuses = ORDER_STATUSES;
  protected readonly customers = signal<Lookup[]>([]);
  protected readonly list = new PagedList<CustomerOrderDto>((q) => this.orders.list(q), { sortBy: 'createdAt', direction: 'desc' });

  ngOnInit(): void {
    this.list.load();
    this.lookups.customers().subscribe({
      next: (c) => this.customers.set(c),
      error: (err) => this.notify.httpError(err, 'Could not load customers.'),
    });
  }

  protected async remove(order: CustomerOrderDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete order',
      message: `Are you sure you want to delete order ${order.orderNumber}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.orders.delete(order.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
