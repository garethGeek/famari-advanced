/** Mirrors trip-module DTOs (com.famari.trip.dto.trip). */

export type TripStatus = 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export const TRIP_STATUSES: TripStatus[] = ['SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'];

export interface TripDto {
  id: number;
  /** TRP-000001 */
  tripNumber: string;
  vehicleId: number | null;
  vehicleRegistrationNumber: string | null;
  vehicleName: string | null;
  driverId: number | null;
  driverName: string | null;
  driverPhone: string | null;
  driverLicenseNumber: string | null;
  customerId: number | null;
  customerName: string | null;
  customerType: string | null;
  customerPhone: string | null;
  origin: string;
  destination: string;
  route: string;
  departureTime: string;
  arrivalTime: string | null;
  distance: number | null;
  fuelCost: number | null;
  totalCost: number | null;
  cargoWeight: number | null;
  status: TripStatus;
  notes: string | null;
  overdue: boolean;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string | null;
  updatedBy: string | null;
}

/** POST /trips (PHP trips/create form). Dates yyyy-MM-dd, times HH:mm. */
export interface TripCreateRequest {
  vehicleId: number;
  driverId: number;
  customerId: number;
  origin: string;
  destination: string;
  startDate: string;
  startTime: string;
  endDate?: string | null;
  endTime?: string | null;
  distance?: number | null;
  totalCost?: number | null;
  purpose?: string | null;
}

/** PUT /trips/{id} (PHP trips/edit form). Date-times yyyy-MM-ddTHH:mm:ss. */
export interface TripUpdateRequest {
  vehicleId: number;
  driverId: number;
  customerId: number;
  origin: string;
  destination: string;
  departureTime: string;
  arrivalTime: string;
  status: TripStatus;
  cargoDescription: string;
  cargoWeight: number;
  totalCost: number;
  distance?: number | null;
  fuelCost?: number | null;
}

export interface TripStats {
  totalTrips: number;
  scheduled: number;
  inProgress: number;
  completed: number;
  cancelled: number;
  totalRevenue: number;
  totalFuelCost: number;
  totalDistance: number;
}
