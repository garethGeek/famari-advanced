/** Mirrors customer-module DTOs (com.famari.customer.dto.customer). */

export type CustomerType = 'INDIVIDUAL' | 'COMPANY' | 'GOVERNMENT' | 'NGO';
export type CustomerStatus = 'ACTIVE' | 'INACTIVE';

export const CUSTOMER_TYPES: CustomerType[] = ['INDIVIDUAL', 'COMPANY', 'GOVERNMENT', 'NGO'];
export const CUSTOMER_STATUSES: CustomerStatus[] = ['ACTIVE', 'INACTIVE'];

export interface CustomerDto {
  id: number;
  name: string;
  email: string | null;
  phone: string | null;
  type: CustomerType;
  status: CustomerStatus;
  address: string | null;
  city: string | null;
  postalCode: string | null;
  country: string | null;
  fullAddress: string | null;
  notes: string | null;
  /** Detail endpoint only. */
  ordersCount: number | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string | null;
  updatedBy: string | null;
}

export interface CustomerRequest {
  name: string;
  email: string;
  phone: string;
  type: CustomerType;
  address?: string | null;
  notes?: string | null;
  city?: string | null;
  postalCode?: string | null;
  country?: string | null;
  status?: CustomerStatus | null;
}

/** Row of the customer's "Recent Trips" table (subset of the trip-module TripDto). */
export interface CustomerTripDto {
  id: number;
  tripNumber: string;
  origin: string;
  destination: string;
  vehicleRegistrationNumber: string | null;
  status: string;
  departureTime: string;
  totalCost: number | null;
  createdAt: string;
}

/** GET /trips/stats?customerId= */
export interface CustomerTripStats {
  totalTrips: number;
  scheduled: number;
  inProgress: number;
  completed: number;
  cancelled: number;
  totalRevenue: number;
}
