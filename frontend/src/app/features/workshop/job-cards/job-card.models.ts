/** Job card DTOs (backend com.famari.workshop.dto.jobcard). */

export type JobCardStatus = 'CREATED' | 'ON_HOLD' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
export type JobCardPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export const JOB_CARD_STATUSES: JobCardStatus[] = ['CREATED', 'ON_HOLD', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'];
export const JOB_CARD_PRIORITIES: JobCardPriority[] = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];

export interface JobCardRequisitionSummary {
  id: number;
  requisitionNumber: string;
  itemCount: number;
  totalAmount: number;
  status: string;
  createdAt: string;
}

export interface JobCardDto {
  id: number;
  jobCardNumber: string;
  vehicleId: number | null;
  vehicleName: string | null;
  vehicleRegistrationNumber: string | null;
  maintenanceRequestId: number | null;
  maintenanceRequestTitle: string | null;
  createdByUserId: number | null;
  createdByUserName: string | null;
  assignedToId: number | null;
  assignedToName: string | null;
  title: string;
  description: string;
  priority: JobCardPriority;
  status: JobCardStatus;
  diagnosis: string | null;
  workSummary: string | null;
  estimatedCost: number | null;
  actualCost: number | null;
  estimatedHours: number | null;
  actualHours: number | null;
  startedAt: string | null;
  completedAt: string | null;
  currentMileage: number | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string | null;
  // detail only (null on list rows, except canEdit)
  requisitions?: JobCardRequisitionSummary[] | null;
  hasActiveRequisitions?: boolean | null;
  allRequisitionsApproved?: boolean | null;
  canEdit?: boolean | null;
  canStart?: boolean | null;
  canHold?: boolean | null;
  canComplete?: boolean | null;
  canDelete?: boolean | null;
  canAddRequisition?: boolean | null;
}

export interface JobCardRequest {
  vehicleId: number;
  maintenanceRequestId?: number | null;
  assignedToId?: number | null;
  title: string;
  description: string;
  priority: JobCardPriority;
  diagnosis?: string | null;
  estimatedCost?: number | null;
  estimatedHours?: number | null;
  currentMileage?: number | null;
  notes?: string | null;
}

export interface JobCardCompleteRequest {
  workSummary: string;
  actualCost?: number | null;
  actualHours?: number | null;
  notes?: string | null;
}

export interface JobCardDefaults {
  maintenanceRequestId: number;
  maintenanceRequestTitle: string | null;
  vehicleId: number | null;
  vehicleName: string | null;
  title: string | null;
  description: string | null;
}

/** Badge colors of the PHP job card screens. */
export function jobCardStatusColor(status: string | null | undefined): string {
  switch (status) {
    case 'COMPLETED':
      return 'success';
    case 'IN_PROGRESS':
      return 'primary';
    case 'ON_HOLD':
      return 'warning';
    case 'CANCELLED':
      return 'danger';
    default:
      return 'secondary';
  }
}

export function jobCardPriorityColor(priority: string | null | undefined): string {
  switch (priority) {
    case 'URGENT':
      return 'danger';
    case 'HIGH':
      return 'warning';
    default:
      return 'info';
  }
}
