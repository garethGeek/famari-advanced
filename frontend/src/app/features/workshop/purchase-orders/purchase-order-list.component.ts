import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { PURCHASE_ORDER_STATUSES } from '../models/maintenance-options';
import { PurchaseOrderAction, PurchaseOrderDto } from '../models/purchase-order.models';
import { PurchaseOrderService } from '../services/purchase-order.service';
import { notifyWorkflow } from '../services/workflow-feedback';
import { PURCHASE_ORDER_CONFIRMS, purchaseOrderColor } from './purchase-order-actions';

/** PHP workshop/purchase-orders/index.blade.php (view / approve / mark received). */
@Component({
  selector: 'app-purchase-order-list',
  imports: [
    DatePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    MoneyPipe,
  ],
  templateUrl: './purchase-order-list.component.html',
})
export class PurchaseOrderListComponent implements OnInit {
  private readonly orders = inject(PurchaseOrderService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<PurchaseOrderDto>((q) => this.orders.list(q), {
    sortBy: 'createdAt',
    direction: 'desc',
  });
  protected readonly statuses = PURCHASE_ORDER_STATUSES;
  protected readonly busyId = signal<number | null>(null);
  protected readonly color = purchaseOrderColor;

  ngOnInit(): void {
    this.list.load();
  }

  protected async act(po: PurchaseOrderDto, action: PurchaseOrderAction): Promise<void> {
    const ok = await this.confirm.ask({ ...PURCHASE_ORDER_CONFIRMS[action], message: `${po.poNumber}: ${PURCHASE_ORDER_CONFIRMS[action].message}` });
    if (!ok) {
      return;
    }
    this.busyId.set(po.id);
    this.orders.action(po.id, action).subscribe({
      next: (r) => {
        this.busyId.set(null);
        notifyWorkflow(this.notify, r.description);
        this.list.load();
      },
      error: (err) => {
        this.busyId.set(null);
        this.notify.httpError(err);
        this.list.load();
      },
    });
  }
}
