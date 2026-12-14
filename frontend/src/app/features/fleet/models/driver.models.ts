/** Mirrors com.famari.fleet.dto.driver.* and dto.alert.* */

import { Option } from './vehicle.models';

export type DriverStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED';
export type DriverType = 'EMPLOYEE' | 'EXTERNAL';
export type LicenseStatus = 'VALID' | 'EXPIRING_SOON' | 'EXPIRED';

export const DRIVER_STATUSES: Option<DriverStatus>[] = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
  { value: 'SUSPENDED', label: 'Suspended' },
];

export const DRIVER_TYPES: Option<DriverType>[] = [
  { value: 'EMPLOYEE', label: 'Staff Drivers' },
  { value: 'EXTERNAL', label: 'External Drivers' },
];

export interface DriverTrip {
  id: number;
  origin: string;
  destination: string;
  status: string;
  departureTime: string | null;
  createdAt: string | null;
}

export interface Driver {
  id: number;
  firstName: string;
  lastName: string;
  fullName: string;
  licenseNumber: string;
  licenseExpiry: string;
  licenseStatus: LicenseStatus | null;
  daysToLicenseExpiry: number | null;
  phone: string | null;
  email: string | null;
  status: DriverStatus;
  driverType: DriverType;
  employeeId: number | null;
  employeeNumber: string | null;
  department: string | null;
  position: string | null;
  hireDate: string | null;
  createdAt: string;
  updatedAt: string | null;
  /** Only on GET /fleet/drivers/{id}. */
  totalTrips: number | null;
  recentTrips: DriverTrip[] | null;
}

export interface DriverStats {
  totalDrivers: number;
  activeDrivers: number;
  employeeDrivers: number;
  externalDrivers: number;
  expiringSoon: number;
}

export interface DriverEmployee {
  id: number;
  employeeNumber: string;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string | null;
  phone: string | null;
  department: string | null;
  position: string | null;
}

export interface DriverCreateRequest {
  employeeId: number | null;
  firstName: string | null;
  lastName: string | null;
  email: string | null;
  phone: string | null;
  licenseNumber: string;
  licenseExpiry: string;
  status: DriverStatus | '';
}

export interface DriverUpdateRequest {
  firstName: string;
  lastName: string;
  email: string | null;
  phone: string | null;
  licenseNumber: string;
  licenseExpiry: string;
  status: DriverStatus | '';
}

export interface LicenseExpiryAlert {
  days: number;
  expiringSoon: number;
  expired: number;
  drivers: Driver[];
}
