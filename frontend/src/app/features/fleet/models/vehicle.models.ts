/** Mirrors com.famari.fleet.dto.vehicle.* */

export type VehicleStatus = 'AVAILABLE' | 'IN_USE' | 'MAINTENANCE' | 'OUT_OF_SERVICE';
export type VehicleType = 'TRUCK' | 'VAN' | 'CAR' | 'TRAILER';
export type VehicleFuelType = 'PETROL' | 'DIESEL' | 'ELECTRIC' | 'HYBRID';

export interface Option<T extends string> {
  value: T;
  label: string;
}

export const VEHICLE_STATUSES: Option<VehicleStatus>[] = [
  { value: 'AVAILABLE', label: 'Available' },
  { value: 'IN_USE', label: 'In Use' },
  { value: 'MAINTENANCE', label: 'Maintenance' },
  { value: 'OUT_OF_SERVICE', label: 'Out of Service' },
];

export const VEHICLE_TYPES: Option<VehicleType>[] = [
  { value: 'TRUCK', label: 'Truck' },
  { value: 'VAN', label: 'Van' },
  { value: 'CAR', label: 'Car' },
  { value: 'TRAILER', label: 'Trailer' },
];

export const VEHICLE_FUEL_TYPES: Option<VehicleFuelType>[] = [
  { value: 'PETROL', label: 'Petrol' },
  { value: 'DIESEL', label: 'Diesel' },
  { value: 'ELECTRIC', label: 'Electric' },
  { value: 'HYBRID', label: 'Hybrid' },
];

export interface VehicleStatistics {
  ageYears: number;
  totalTrips: number;
  fuelUsedLiters: number;
  fuelRecords: number;
  maintenanceRecords: number;
}

export interface Vehicle {
  id: number;
  make: string;
  model: string;
  year: number;
  fullName: string;
  registrationNumber: string;
  chassisNumber: string;
  fuelType: VehicleFuelType;
  type: VehicleType;
  capacity: number | null;
  status: VehicleStatus;
  currentMileage: number | null;
  color: string | null;
  engineNumber: string | null;
  purchasePrice: number | null;
  purchaseDate: string | null;
  insuranceProvider: string | null;
  insurancePolicyNumber: string | null;
  insuranceExpiry: string | null;
  registrationExpiry: string | null;
  fitnessExpiry: string | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string | null;
  /** Only on GET /fleet/vehicles/{id}. */
  statistics: VehicleStatistics | null;
}

export interface VehicleRequest {
  make: string;
  model: string;
  year: number | null;
  registrationNumber: string;
  chassisNumber: string;
  fuelType: VehicleFuelType | '';
  type: VehicleType | '';
  capacity: number | null;
  status: VehicleStatus | '';
  currentMileage: number | null;
  color: string | null;
  engineNumber: string | null;
  purchasePrice: number | null;
  purchaseDate: string | null;
  insuranceProvider: string | null;
  insurancePolicyNumber: string | null;
  insuranceExpiry: string | null;
  registrationExpiry: string | null;
  fitnessExpiry: string | null;
  notes: string | null;
}

export interface TrailerRequest {
  make: string;
  model: string;
  year: number | null;
  registrationNumber: string;
  chassisNumber: string;
  capacity: number | null;
  status: VehicleStatus | '';
  color: string | null;
  purchasePrice: number | null;
  purchaseDate: string | null;
  insuranceProvider: string | null;
  insuranceExpiry: string | null;
  registrationExpiry: string | null;
  fitnessExpiry: string | null;
  notes: string | null;
}

export interface VehicleCreateRequest extends VehicleRequest {
  registerTrailer: boolean;
  trailer: TrailerRequest | null;
}
