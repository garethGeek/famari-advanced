import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PurchaseOrderAction, PurchaseOrderDto } from '../models/purchase-order.models';
import { PurchaseOrderService } from '../services/purchase-order.service';
import { notifyWorkflow } from '../services/workflow-feedback';
import { PURCHASE_ORDER_CONFIRMS, purchaseOrderColor } from './purchase-order-actions';

/** PHP workshop/purchase-orders/show.blade.php */
@Component({
  selector: 'app-purchase-order-detail',
  imports: [DatePipe, RouterLink, PageHeaderComponent, LoadingComponent, StatusBadgeComponent, MoneyPipe],
  templateUrl: './purchase-order-detail.component.html',
})
export class PurchaseOrderDetailComponent implements OnInit {
  /** Route parameter :id */
  readonly id = input.required<string>();

  private readonly orders = inject(PurchaseOrderService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly order = signal<PurchaseOrderDto | null>(null);
  protected readonly loadFailed = signal(false);
  protected readonly busy = signal<PurchaseOrderAction | null>(null);
  protected readonly color = purchaseOrderColor;

  ngOnInit(): void {
    this.load();
  }

  protected async act(action: PurchaseOrderAction): Promise<void> {
    const po = this.order();
    if (!po || !(await this.confirm.ask(PURCHASE_ORDER_CONFIRMS[action]))) {
      return;
    }
    this.busy.set(action);
    this.orders.action(po.id, action).subscribe({
      next: (r) => {
        this.busy.set(null);
        notifyWorkflow(this.notify, r.description);
        this.order.set(r.data);
      },
      error: (err) => {
        this.busy.set(null);
        this.notify.httpError(err);
        this.load();
      },
    });
  }

  private load(): void {
    this.orders.get(this.id()).subscribe({
      next: (po) => this.order.set(po),
      error: (err) => {
        this.loadFailed.set(true);
        this.notify.httpError(err, 'Could not load the purchase order.');
      },
    });
  }
}
