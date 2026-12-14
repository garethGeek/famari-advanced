export type PurchaseOrderStatus = 'PENDING' | 'APPROVED' | 'ORDERED' | 'RECEIVED' | 'CANCELLED';

export interface PurchaseOrderItemDto {
  id: number;
  sparePartId: number | null;
  sparePartName: string | null;
  partNumber: string | null;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  currentStock: number | null;
}

/** GET /workshop/purchase-orders (PurchaseOrderResponseDto); items on the detail only. */
export interface PurchaseOrderDto {
  id: number;
  poNumber: string;
  status: PurchaseOrderStatus;
  totalAmount: number;
  supplierName: string | null;
  supplierContact: string | null;
  notes: string | null;
  createdById: number | null;
  createdByName: string;
  maintenanceRequestId: number | null;
  maintenanceRequestTitle: string | null;
  maintenanceRequestDescription: string | null;
  vehicleRegistrationNumber: string | null;
  vehicleMake: string | null;
  vehicleModel: string | null;
  approvedBy: string | null;
  approvedAt: string | null;
  orderedAt: string | null;
  receivedAt: string | null;
  canApprove: boolean;
  canCancel: boolean;
  canMarkOrdered: boolean;
  canReceive: boolean;
  items: PurchaseOrderItemDto[] | null;
  createdAt: string | null;
  updatedAt: string | null;
}

/** Workflow actions: POST /workshop/purchase-orders/{id}/{action}. */
export type PurchaseOrderAction = 'approve' | 'cancel' | 'order' | 'receive';
