/** GET /workshop/maintenance-records (MaintenanceRecordResponseDto). */
export interface MaintenanceRecordDto {
  id: number;
  vehicleId: number;
  vehicleRegistrationNumber: string | null;
  vehicleMake: string | null;
  vehicleModel: string | null;
  vehicleYear: number | null;
  vehicleType: string | null;
  vehicleStatus: string | null;
  vehicleCurrentMileage: number | null;
  type: string;
  typeDisplay: string;
  description: string;
  serviceDate: string;
  cost: number;
  serviceProvider: string | null;
  mileage: number | null;
  nextServiceDate: string | null;
  overdue: boolean;
  daysUntilService: number | null;
  createdAt: string | null;
  updatedAt: string | null;
}

/** POST/PUT body (MaintenanceRecordRequestDto). Dates are yyyy-MM-dd. */
export interface MaintenanceRecordRequest {
  vehicleId: number;
  type: string;
  description: string;
  cost: number;
  serviceDate: string;
  nextServiceDate: string | null;
  mileage: number | null;
  serviceProvider: string | null;
}

/** GET /workshop/maintenance-records/stats. */
export interface MaintenanceRecordStats {
  totalRecords: number;
  totalCost: number;
  thisMonth: number;
  upcoming: number;
  overdue: number;
}
