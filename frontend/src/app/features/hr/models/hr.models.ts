/** HR module API shapes (backend hr-module DTOs). Dates are ISO strings (yyyy-MM-dd), times HH:mm:ss. */

export interface Option<T extends string = string> {
  value: T;
  label: string;
}

export function optionLabel(options: readonly Option[], value: string | null | undefined): string {
  return options.find((o) => o.value === value)?.label ?? '';
}

// ------------------------------------------------------------------ employees

/** Department choices of the PHP employee forms; values saved earlier are added from the API. */
export const DEPARTMENTS: Option[] = [
  { value: 'logistics', label: 'Logistics' },
  { value: 'operations', label: 'Operations' },
  { value: 'finance', label: 'Finance' },
  { value: 'hr', label: 'Human Resources' },
  { value: 'maintenance', label: 'Maintenance' },
  { value: 'management', label: 'Management' },
];

export interface Employee {
  id: number;
  employeeNumber: string;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string;
  phone: string | null;
  department: string;
  position: string;
  hireDate: string;
  basicSalary: number;
  hourlyRate: number | null;
  bankAccountNumber: string | null;
  taxId: string | null;
  isActive: boolean;
  biometricId: number | null;
  cardNumber: string | null;
  hasDevicePassword: boolean;
  biometricEnrolled: boolean;
  lastDeviceSync: string | null;
  createdAt: string;
  updatedAt: string | null;
}

export interface EmployeeRequest {
  employeeNumber: string | null;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  department: string;
  position: string;
  hireDate: string;
  basicSalary: number | null;
  hourlyRate: number | null;
  bankAccountNumber: string | null;
  taxId: string | null;
  isActive: boolean;
}

export interface DepartmentCount {
  department: string;
  count: number;
}

export interface EmployeeStats {
  totalEmployees: number;
  activeEmployees: number;
  inactiveEmployees: number;
  departmentStats: DepartmentCount[];
}

export interface NextEmployeeNumber {
  nextEmployeeNumber: string;
  format: string;
  year: string;
}

export interface EmployeeAttendanceSummary {
  employeeId: number;
  startDate: string;
  endDate: string;
  totalDays: number;
  presentDays: number;
  absentDays: number;
  lateDays: number;
  overtimeDays: number;
  totalMinutes: number;
  overtimeMinutes: number;
}

// ------------------------------------------------------------------ attendance

export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'EARLY_DEPARTURE' | 'HALF_DAY' | 'OVERTIME';

export const ATTENDANCE_STATUSES: Option<AttendanceStatus>[] = [
  { value: 'PRESENT', label: 'Present' },
  { value: 'ABSENT', label: 'Absent' },
  { value: 'LATE', label: 'Late' },
  { value: 'EARLY_DEPARTURE', label: 'Early Departure' },
  { value: 'HALF_DAY', label: 'Half Day' },
  { value: 'OVERTIME', label: 'Overtime' },
];

/** Badge colors of the PHP attendance table. */
export const ATTENDANCE_STATUS_COLORS: Record<AttendanceStatus, string> = {
  PRESENT: 'primary',
  ABSENT: 'danger',
  LATE: 'warning',
  EARLY_DEPARTURE: 'warning',
  HALF_DAY: 'info',
  OVERTIME: 'success',
};

export interface Attendance {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeNumber: string;
  department: string | null;
  attendanceDate: string;
  checkInTime: string | null;
  checkOutTime: string | null;
  totalMinutes: number;
  overtimeMinutes: number;
  status: AttendanceStatus;
  remarks: string | null;
  notes: string | null;
  isManualEntry: boolean;
  deviceId: string | null;
  deviceSerial: string | null;
  deviceName: string | null;
  createdByName: string | null;
  createdAt: string;
  updatedAt: string | null;
}

export interface AttendanceRequest {
  employeeId: number | null;
  attendanceDate: string;
  checkInTime: string;
  checkOutTime: string | null;
  status: AttendanceStatus | null;
  notes: string | null;
}

export interface AttendanceStats {
  totalEmployees: number;
  present: number;
  absent: number;
  late: number;
  total: number;
}

export interface AttendanceExportRow {
  employeeNumber: string;
  employeeName: string;
  department: string;
  date: string;
  checkIn: string;
  checkOut: string;
  hoursWorked: string;
  status: string;
  source: string;
  device: string;
  notes: string;
}

export interface AttendanceFilter {
  startDate?: string;
  endDate?: string;
  employeeId?: number | string;
  department?: string;
  deviceId?: string;
}

// ------------------------------------------------------------------ payroll

export type PayrollStatus = 'PENDING' | 'PROCESSED' | 'CANCELLED';
export type PayrollType = 'REGULAR' | 'BONUS' | 'OVERTIME' | 'COMMISSION' | 'ADJUSTMENT';

export const PAYROLL_TYPES: Option<PayrollType>[] = [
  { value: 'REGULAR', label: 'Regular Payroll' },
  { value: 'BONUS', label: 'Bonus Payment' },
  { value: 'OVERTIME', label: 'Overtime Payment' },
  { value: 'COMMISSION', label: 'Commission' },
  { value: 'ADJUSTMENT', label: 'Adjustment' },
];

export const PAYROLL_STATUSES: Option<PayrollStatus>[] = [
  { value: 'PROCESSED', label: 'Processed' },
  { value: 'PENDING', label: 'Pending' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

export const MONTHS: Option[] = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
].map((label, i) => ({ value: String(i + 1), label }));

export interface PayrollRunSummary {
  payrollNumber: string;
  payrollType: PayrollType;
  payPeriodStart: string;
  payPeriodEnd: string;
  payDate: string;
  status: PayrollStatus;
  employeeCount: number;
  totalGross: number;
  totalDeductions: number;
  totalNet: number;
  processedAt: string | null;
  createdAt: string;
}

export interface PayrollEntry {
  id: number | null;
  employeeId: number;
  employeeNumber: string;
  employeeName: string;
  department: string | null;
  position: string | null;
  basicSalary: number;
  hourlyRate: number | null;
  basicPay: number;
  overtimeHours: number;
  overtimePay: number;
  allowances: number;
  bonus: number;
  commission: number;
  grossPay: number;
  taxDeduction: number;
  nssfDeduction: number;
  nhifDeduction: number;
  otherDeductions: number;
  totalDeductions: number;
  netPay: number;
  status: PayrollStatus | null;
  payslipId: number | null;
  payslipNumber: string | null;
}

export interface PayrollRunDetail {
  summary: PayrollRunSummary;
  notes: string | null;
  createdBy: string | null;
  entries: PayrollEntry[];
}

export interface PayrollPreview {
  employeeCount: number;
  totalGross: number;
  totalDeductions: number;
  totalNet: number;
  entries: PayrollEntry[];
}

export interface PayrollStats {
  totalPayroll: number;
  processedRuns: number;
  pendingRuns: number;
  thisMonthRuns: number;
}

/** Per-employee amounts; empty values use the defaults (basic salary, attendance overtime, 0). */
export interface PayrollLineRequest {
  employeeId: number;
  basicPay?: number | null;
  overtimeHours?: number | null;
  allowances?: number | null;
  bonus?: number | null;
  commission?: number | null;
  taxDeduction?: number | null;
  nssfDeduction?: number | null;
  nhifDeduction?: number | null;
  otherDeductions?: number | null;
}

export interface PayrollRequest {
  payPeriodStart: string;
  payPeriodEnd: string;
  payDate: string;
  payrollType: PayrollType;
  department: string | null;
  includeAllEmployees: boolean;
  employees: PayrollLineRequest[];
  notes: string | null;
}

// ------------------------------------------------------------------ ZKTeco devices

export interface ZktecoDevice {
  id: number;
  name: string;
  deviceId: string;
  serialNumber: string;
  ipAddress: string;
  port: number;
  location: string | null;
  model: string | null;
  isActive: boolean;
  lastSyncAt: string | null;
  lastSync: string | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string | null;
}

export interface ZktecoDeviceRequest {
  name: string;
  deviceId: string | null;
  serialNumber: string;
  ipAddress: string;
  port: number | null;
  location: string | null;
  model: string | null;
  isActive: boolean;
  notes: string | null;
}

export interface ZktecoDeviceDetail {
  device: ZktecoDevice;
  totalRecords: number;
  todayRecords: number;
  checkInsToday: number;
  checkOutsToday: number;
  recentAttendances: Attendance[];
}

export interface ConnectionTestResult {
  deviceId: number;
  deviceName: string;
  success: boolean;
  message: string;
  responseTimeMs: number | null;
  firmwareVersion: string | null;
}

export type DeviceConnectionStatus = 'ONLINE' | 'PARTIAL' | 'OFFLINE' | 'ERROR';

export interface DeviceRealTimeStatus {
  deviceId: number;
  deviceName: string;
  status: DeviceConnectionStatus;
  message: string;
  responseTimeMs: number | null;
  lastCheck: string;
  color: string;
}

export interface DeviceInfo {
  deviceId: number;
  deviceName: string;
  firmwareVersion: string | null;
  serialNumber: string | null;
  platform: string | null;
  deviceModelName: string | null;
  macAddress: string | null;
  deviceTime: string | null;
  userCount: number;
  userCapacity: number;
  fingerprintCount: number;
  fingerprintCapacity: number;
  recordCount: number;
  recordCapacity: number;
  cardCount: number;
  faceCount: number;
  serialNumberMismatch: boolean;
}

export interface DeviceHealth {
  deviceId: number;
  deviceName: string;
  ipAddress: string;
  port: number;
  active: boolean;
  reachable: boolean;
  canConnect: boolean;
  online: boolean;
  status: string;
  responseTimeMs: number | null;
  connectionTimeMs: number | null;
  commandTest: string | null;
  firmwareVersion: string | null;
  userCount: number | null;
  recordCount: number | null;
  lastCheck: string;
  errors: string[];
}

export interface DeviceHealthReport {
  devices: DeviceHealth[];
  totalChecked: number;
  online: number;
  offline: number;
  averageResponseTimeMs: number | null;
  healthScore: number;
}

export interface DeviceStatistics {
  totalDevices: number;
  enabledDevices: number;
  onlineDevices: number;
  offlineDevices: number;
  totalUsers: number;
  onlinePercentage: number;
  averageUsersPerDevice: number;
  averageResponseTimeMs: number | null;
  maxResponseTimeMs: number | null;
  minResponseTimeMs: number | null;
  deviceDetails: DeviceHealth[];
  lastUpdated: string;
}

export interface DeviceSyncStatus {
  deviceId: number;
  deviceName: string;
  online: boolean;
  usersOnDevice: number | null;
  usersInSystem: number;
  syncNeeded: boolean;
  todayRecords: number;
  lastSyncAt: string | null;
  error: string | null;
}

export interface AttendanceSyncRequest {
  startDate: string | null;
  endDate: string | null;
}

export interface AttendanceSyncResult {
  deviceId: number;
  deviceName: string;
  success: boolean;
  startDate: string;
  endDate: string;
  totalRecords: number;
  newRecords: number;
  updatedRecords: number;
  skippedRecords: number;
  errors: string[] | null;
  message: string;
}

export interface BulkAttendanceSyncResult {
  devicesSynced: number;
  devicesFailed: number;
  totalRecords: number;
  newRecords: number;
  updatedRecords: number;
  results: AttendanceSyncResult[];
  message: string;
}

export interface UserSyncResult {
  deviceId: number;
  deviceName: string;
  success: boolean;
  totalUsers: number;
  syncedCount: number;
  failedCount: number;
  errors: string[];
  message: string;
}

export interface DeviceUser {
  uid: number;
  userId: string;
  name: string;
  cardNumber: number | null;
  privilege: number;
}

export interface UserImportResult {
  deviceId: number;
  deviceName: string;
  totalDeviceUsers: number;
  updatedUsers: number;
  unmatchedUsers: DeviceUser[];
  errors: string[];
  message: string;
}

export interface DeviceLogClearResult {
  deviceId: number;
  deviceName: string;
  clearedRecords: number;
  message: string;
}

export interface SyncEmployee {
  id: number;
  employeeNumber: string;
  name: string;
  department: string | null;
  position: string | null;
  biometricId: number | null;
  cardNumber: string | null;
  hasDevicePassword: boolean;
  lastDeviceSync: string | null;
  readyForSync: boolean;
  missingCredentials: string[];
}

export interface SyncEmployees {
  deviceId: number;
  deviceName: string;
  totalEmployees: number;
  readyForSync: number;
  withCredentials: number;
  employees: SyncEmployee[];
}

export interface BiometricCredentials {
  employeeId: number;
  employeeName: string;
  biometricId: number;
  cardNumber: string;
  devicePassword: string;
}
