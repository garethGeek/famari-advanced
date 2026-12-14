import { ConfirmOptions } from '../../../core/services/confirm.service';
import { PurchaseOrderAction } from '../models/purchase-order.models';

/** Confirmation texts of the PHP purchase order pages. */
export const PURCHASE_ORDER_CONFIRMS: Record<PurchaseOrderAction, ConfirmOptions> = {
  approve: {
    title: 'Approve Purchase Order',
    message: 'Are you sure you want to approve this purchase order? This will change the status to "Approved".',
    variant: 'success',
    confirmText: 'Approve',
  },
  cancel: {
    title: 'Cancel Purchase Order',
    message:
      'Are you sure you want to cancel this purchase order? This action cannot be undone. Parts waiting for it go back to "Requested".',
    variant: 'danger',
    confirmText: 'Cancel PO',
    cancelText: 'Keep',
  },
  order: {
    title: 'Mark as Ordered',
    message: 'Mark this purchase order as ordered with supplier?',
    variant: 'primary',
    confirmText: 'Mark Ordered',
  },
  receive: {
    title: 'Mark as Received',
    message:
      'Mark this purchase order as received? This will update inventory levels and allocate the parts to the waiting maintenance request.',
    variant: 'primary',
    confirmText: 'Mark Received',
  },
};

/** PHP status colours: pending warning, approved info, ordered primary, received success, cancelled danger. */
export function purchaseOrderColor(status: string | null | undefined): string {
  switch (status) {
    case 'PENDING':
      return 'warning';
    case 'APPROVED':
      return 'info';
    case 'ORDERED':
      return 'primary';
    case 'RECEIVED':
      return 'success';
    case 'CANCELLED':
      return 'danger';
    default:
      return 'secondary';
  }
}
