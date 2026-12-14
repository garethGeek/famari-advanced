export type MaintenanceRequestPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
export type MaintenanceRequestType = 'PREVENTIVE' | 'CORRECTIVE' | 'EMERGENCY' | 'ROUTINE';
export type MaintenanceRequestStatus =
  | 'PENDING'
  | 'INSPECTING'
  | 'PARTS_REQUESTED'
  | 'APPROVED'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'CANCELLED';
export type SparePartRequestStatus = 'REQUESTED' | 'APPROVED' | 'REJECTED' | 'ORDERED' | 'RECEIVED' | 'USED';

/** A spare part requested for a maintenance request (SparePartRequestResponseDto). */
export interface SparePartRequestDto {
  id: number;
  maintenanceRequestId: number;
  sparePartId: number;
  sparePartName: string | null;
  partNumber: string | null;
  unitCost: number | null;
  stockQuantity: number | null;
  quantityRequested: number;
  quantityApproved: number | null;
  quantityUsed: number | null;
  totalCost: number | null;
  estimatedCost: number | null;
  actualCost: number | null;
  status: SparePartRequestStatus;
  justification: string | null;
  requestedDate: string | null;
  approvedDate: string | null;
  approvedById: number | null;
  approvedByName: string | null;
  approvalNotes: string | null;
  canDecide: boolean;
}

export interface RelatedPurchaseOrderDto {
  id: number;
  poNumber: string;
  status: string;
  totalAmount: number;
  createdAt: string | null;
}

/** GET /workshop/maintenance-requests (MaintenanceRequestResponseDto); child lists on the detail only. */
export interface MaintenanceRequestDto {
  id: number;
  title: string;
  description: string;
  vehicleId: number;
  vehicleRegistrationNumber: string | null;
  vehicleMake: string | null;
  vehicleModel: string | null;
  vehicleYear: number | null;
  vehicleChassisNumber: string | null;
  requestedBy: string;
  assignedToId: number | null;
  assignedToName: string | null;
  assignedToPhone: string | null;
  priority: MaintenanceRequestPriority;
  maintenanceType: MaintenanceRequestType;
  status: MaintenanceRequestStatus;
  requestedDate: string | null;
  scheduledDate: string | null;
  startedDate: string | null;
  completedDate: string | null;
  estimatedHours: number | null;
  actualHours: number | null;
  notes: string | null;
  initialDiagnosis: string | null;
  finalReport: string | null;
  estimatedCost: number | null;
  actualCost: number | null;
  currentMileage: number | null;
  canAssignTechnician: boolean;
  canUpdateDiagnosis: boolean;
  canRequestParts: boolean;
  canComplete: boolean;
  sparePartRequests: SparePartRequestDto[] | null;
  purchaseOrders: RelatedPurchaseOrderDto[] | null;
  createdAt: string | null;
  updatedAt: string | null;
}

export interface MaintenanceRequestStats {
  pending: number;
  inProgress: number;
  completed: number;
  partsPending: number;
}

/** POST /workshop/maintenance-requests. */
export interface MaintenanceRequestRequest {
  vehicleId: number;
  requestedBy: string;
  description: string;
  priority: MaintenanceRequestPriority;
  maintenanceType: MaintenanceRequestType;
  scheduledDate: string | null;
  estimatedHours: number | null;
  notes: string | null;
}

export interface DiagnosisRequest {
  diagnosis: string;
  estimatedCost: number | null;
  actualHours: number | null;
}

export interface PartLineRequest {
  sparePartId: number;
  quantity: number;
}

export interface RequestPartsRequest {
  items: PartLineRequest[];
  justification: string | null;
}

export interface CompleteWorkRequest {
  completionNotes: string;
  finalCost: number | null;
  completionDate: string;
}
