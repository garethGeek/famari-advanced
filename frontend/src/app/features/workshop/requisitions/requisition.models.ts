/** Requisition DTOs (backend com.famari.workshop.dto.requisition). */

export type RequisitionStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'MANAGER_PENDING'
  | 'MANAGER_REJECTED'
  | 'HEAD_PENDING'
  | 'HEAD_REJECTED'
  | 'APPROVED'
  | 'COMPLETED';

export type RequisitionItemStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'FULFILLED';

/** Status filter options with the PHP labels. */
export const REQUISITION_STATUS_LABELS: Record<RequisitionStatus, string> = {
  DRAFT: 'Draft',
  SUBMITTED: 'Submitted',
  MANAGER_PENDING: 'Manager Approval',
  MANAGER_REJECTED: 'Manager Rejected',
  HEAD_PENDING: 'Head Approval',
  HEAD_REJECTED: 'Head Rejected',
  APPROVED: 'Approved',
  COMPLETED: 'Completed',
};

export const REQUISITION_STATUSES = Object.keys(REQUISITION_STATUS_LABELS) as RequisitionStatus[];

/** PHP items.*.item_type values (stored lower-case). */
export const REQUISITION_ITEM_TYPES = ['spare_part', 'material', 'supply', 'other'] as const;
export type RequisitionItemType = (typeof REQUISITION_ITEM_TYPES)[number];

export interface RequisitionItemDto {
  id: number;
  itemName: string;
  description: string | null;
  itemType: string;
  inventoryItemId: number | null;
  quantity: number;
  unit: string;
  unitPrice: number;
  totalPrice: number;
  remarks: string | null;
  status: RequisitionItemStatus;
}

export interface ApprovalProgress {
  approved: number;
  total: number;
  percentage: number;
  submitted: boolean;
  managerApproved: boolean;
  headApproved: boolean;
}

export interface RequisitionDto {
  id: number;
  requisitionNumber: string;
  jobCardId: number | null;
  jobCardNumber: string | null;
  jobCardTitle: string | null;
  jobCardStatus: string | null;
  vehicleId: number | null;
  vehicleName: string | null;
  vehicleRegistrationNumber: string | null;
  createdByUserId: number | null;
  createdByUserName: string | null;
  managerApprovedById: number | null;
  managerApprovedByName: string | null;
  headApprovedById: number | null;
  headApprovedByName: string | null;
  status: RequisitionStatus;
  totalAmount: number;
  description: string | null;
  reason: string | null;
  managerRemarks: string | null;
  headRemarks: string | null;
  submittedAt: string | null;
  managerApprovedAt: string | null;
  managerRejectedAt: string | null;
  headApprovedAt: string | null;
  headRejectedAt: string | null;
  completedAt: string | null;
  createdAt: string;
  updatedAt: string | null;
  itemCount: number;
  /** Detail and approval queues only. */
  items: RequisitionItemDto[] | null;
  approvalProgress: ApprovalProgress;
  canEdit: boolean;
  canDelete: boolean;
  canSubmit: boolean;
  canManagerDecide: boolean;
  canHeadDecide: boolean;
  canComplete: boolean;
}

export interface RequisitionItemRequest {
  inventoryItemId: number | null;
  newInventoryName: string | null;
  itemType: string;
  quantity: number;
  unit: string | null;
  description?: string | null;
  remarks?: string | null;
}

export interface RequisitionRequest {
  jobCardId?: number | null;
  description: string | null;
  items: RequisitionItemRequest[];
}

/** Active inventory item offered on the form (GET /workshop/requisitions/inventory-items). */
export interface RequisitionInventoryOption {
  id: number;
  name: string;
  sku: string | null;
  category: string | null;
  unitPrice: number | null;
  unitOfMeasure: string | null;
  quantityInStock: number | null;
}

export function requisitionStatusLabel(status: string | null | undefined): string {
  return (status && REQUISITION_STATUS_LABELS[status as RequisitionStatus]) || '';
}

/** Badge colors of the PHP requisition screens. */
export function requisitionStatusColor(status: string | null | undefined): string {
  switch (status) {
    case 'APPROVED':
      return 'success';
    case 'COMPLETED':
      return 'info';
    case 'MANAGER_PENDING':
    case 'HEAD_PENDING':
    case 'SUBMITTED':
      return 'warning';
    case 'DRAFT':
      return 'secondary';
    default:
      return 'danger';
  }
}

export function requisitionItemStatusColor(status: string | null | undefined): string {
  switch (status) {
    case 'APPROVED':
      return 'success';
    case 'FULFILLED':
      return 'info';
    case 'REJECTED':
      return 'danger';
    default:
      return 'secondary';
  }
}
