export type MaintenanceSchedulePriority = 'NORMAL' | 'HIGH' | 'URGENT';
export type MaintenanceScheduleStatus = 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

/** GET /workshop/schedules (MaintenanceScheduleResponseDto). */
export interface MaintenanceScheduleDto {
  id: number;
  vehicleId: number;
  vehicleRegistrationNumber: string | null;
  vehicleMake: string | null;
  vehicleModel: string | null;
  scheduleType: string;
  scheduledDate: string;
  nextServiceDate: string | null;
  description: string | null;
  estimatedHours: number | null;
  assignedTo: string | null;
  priority: MaintenanceSchedulePriority;
  status: MaintenanceScheduleStatus;
  createdAt: string | null;
  updatedAt: string | null;
}

/** POST body: the scheduled date (yyyy-MM-dd) must be after today. */
export interface MaintenanceScheduleCreateRequest {
  vehicleId: number;
  scheduleType: string;
  scheduledDate: string;
  description: string | null;
  estimatedHours: number | null;
  assignedTo: string | null;
  priority: MaintenanceSchedulePriority;
}

/** PUT body: also the status; any scheduled date. */
export interface MaintenanceScheduleUpdateRequest extends MaintenanceScheduleCreateRequest {
  status: MaintenanceScheduleStatus;
}
