/** DTOs of the GPS tracking API (backend tracking-module, /api/v1/tracking). */

export type TrackingDeviceStatus = 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE';
export type FuelSensorStatus = 'ACTIVE' | 'INACTIVE' | 'CALIBRATION_NEEDED';
export type VehicleTripStatus = 'ONGOING' | 'COMPLETED' | 'INCOMPLETE';
export type FuelLevelStatus = 'NO_READING' | 'CRITICAL' | 'LOW' | 'NORMAL' | 'FULL';
export type VehicleFuelType = 'PETROL' | 'DIESEL' | 'ELECTRIC' | 'HYBRID';

// ---------------------------------------------------------------- dashboard

export interface TrackingStats {
  totalVehicles: number;
  trackedVehicles: number;
  onlineDevices: number;
  activeTrips: number;
}

export interface OnlineDevice {
  id: number;
  deviceId: string;
  deviceType: string;
  vehicleId: number | null;
  vehicleRegistrationNumber: string | null;
  lastCommunication: string | null;
  lastSpeed: number | null;
  lastAddress: string | null;
}

export interface TrackingDashboard {
  stats: TrackingStats;
  onlineDevices: OnlineDevice[];
}

export interface VehicleTrackingStatus {
  vehicleId: number;
  make: string;
  model: string;
  year: number | null;
  registrationNumber: string;
  trackingDeviceId: number | null;
  deviceId: string | null;
  deviceType: string | null;
  deviceStatus: TrackingDeviceStatus | null;
  online: boolean;
  lastCommunication: string | null;
  lastAddress: string | null;
  lastLatitude: number | null;
  lastLongitude: number | null;
  lastSpeed: number | null;
  hasFuelSensor: boolean;
  fuelLevel: number | null;
}

// ---------------------------------------------------------------- live / GPS

export interface LivePosition {
  trackingDeviceId: number;
  deviceId: string;
  deviceType: string;
  vehicleId: number | null;
  registrationNumber: string | null;
  make: string | null;
  model: string | null;
  latitude: number | null;
  longitude: number | null;
  speed: number | null;
  heading: number | null;
  address: string | null;
  gpsTime: string | null;
  lastUpdate: string | null;
  online: boolean;
  ignition: boolean | null;
  fuelLevel: number | null;
  sensorFuelLevel: number | null;
}

export interface GpsPoint {
  id: number;
  latitude: number;
  longitude: number;
  speed: number | null;
  heading: number | null;
  altitude: number | null;
  satellites: number | null;
  hdop: number | null;
  validFix: boolean;
  address: string | null;
  gpsTime: string;
  odometer: number | null;
  fuelLevel: number | null;
  ignition: boolean | null;
}

export interface GpsTrackStats {
  distanceKm: number;
  maxSpeed: number;
  avgSpeed: number;
  durationMinutes: number;
  validPoints: number;
}

export interface GpsHistory {
  vehicleId: number | null;
  vehicleRegistrationNumber: string | null;
  trackingDeviceId: number | null;
  deviceId: string | null;
  from: string;
  to: string;
  totalPoints: number;
  truncated: boolean;
  stats: GpsTrackStats;
  points: GpsPoint[];
}

export interface GpsHistoryQuery {
  vehicleId?: number;
  trackingDeviceId?: number;
  /** ISO local date-time. */
  from?: string;
  to?: string;
  validOnly?: boolean;
  limit?: number;
}

// ---------------------------------------------------------------- devices

export interface TrackingDevice {
  id: number;
  deviceId: string;
  deviceType: string;
  deviceModel: string | null;
  simCardNumber: string | null;
  phoneNumber: string | null;
  vehicleId: number | null;
  vehicleRegistrationNumber: string | null;
  vehicleName: string | null;
  status: TrackingDeviceStatus;
  configuration: string | null;
  lastCommunication: string | null;
  lastLatitude: number | null;
  lastLongitude: number | null;
  lastSpeed: number | null;
  lastAddress: string | null;
  online: boolean;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface TrackingDeviceRequest {
  vehicleId: number | null;
  deviceId: string;
  deviceType: string;
  deviceModel: string | null;
  simCardNumber: string | null;
  phoneNumber: string | null;
  status: TrackingDeviceStatus;
  configuration: string | null;
  notes: string | null;
}

// ---------------------------------------------------------------- fuel sensors

export interface CalibrationPoint {
  voltage: number;
  fuelLevel: number;
}

export interface FuelSensor {
  id: number;
  vehicleId: number;
  vehicleRegistrationNumber: string | null;
  vehicleName: string | null;
  trackingDeviceId: number | null;
  deviceId: string | null;
  sensorId: string;
  sensorType: string;
  inputNumber: number | null;
  tankCapacity: number;
  minVoltage: number;
  maxVoltage: number;
  calibrationTable: CalibrationPoint[];
  currentLevel: number | null;
  currentLiters: number | null;
  lastReading: string | null;
  status: FuelSensorStatus;
  needsCalibration: boolean;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface FuelSensorRequest {
  vehicleId: number;
  trackingDeviceId: number | null;
  sensorId: string;
  sensorType: string;
  inputNumber: number | null;
  tankCapacity: number;
  minVoltage: number;
  maxVoltage: number;
  status: FuelSensorStatus;
  calibrationTable: CalibrationPoint[];
  notes: string | null;
}

// ---------------------------------------------------------------- trips

export interface VehicleTrip {
  id: number;
  vehicleId: number;
  vehicleRegistrationNumber: string | null;
  vehicleName: string | null;
  driverId: number | null;
  driverName: string | null;
  trackingDeviceId: number | null;
  deviceId: string | null;
  startTime: string;
  endTime: string | null;
  startLatitude: number | null;
  startLongitude: number | null;
  startAddress: string | null;
  endLatitude: number | null;
  endLongitude: number | null;
  endAddress: string | null;
  distanceKm: number;
  durationMinutes: number;
  inProgress: boolean;
  maxSpeed: number | null;
  avgSpeed: number | null;
  fuelStart: number | null;
  fuelEnd: number | null;
  fuelConsumed: number | null;
  fuelEfficiency: number | null;
  idleTimeMinutes: number | null;
  engineHours: number | null;
  status: VehicleTripStatus;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface VehicleTripRequest {
  vehicleId: number;
  driverId: number | null;
  /** ISO local date-time. */
  startTime: string;
  endTime: string | null;
  distanceKm: number | null;
  fuelConsumed: number | null;
  status: VehicleTripStatus | null;
  origin: string | null;
  destination: string | null;
  notes: string | null;
}

export interface VehicleTripDetail {
  trip: VehicleTrip;
  totalGpsPoints: number;
  routeTruncated: boolean;
  gpsStats: GpsTrackStats;
  route: GpsPoint[];
}

export interface VehicleTripSummary {
  totalTrips: number;
  totalDistance: number;
  totalFuel: number;
  avgEfficiency: number;
}

// ---------------------------------------------------------------- reports

export interface ReportQuery {
  startDate?: string;
  endDate?: string;
  vehicleId?: number | null;
}

export interface DailyActivity {
  date: string;
  label: string;
  distance: number;
  fuel: number;
}

export interface TopPerformer {
  vehicleId: number;
  vehicle: string;
  registrationNumber: string | null;
  value: number;
}

export interface VehicleSummaryRow {
  vehicleId: number;
  vehicleName: string;
  registrationNumber: string | null;
  totalTrips: number;
  totalDistance: number;
  totalFuel: number;
  avgEfficiency: number;
  totalDurationMinutes: number;
  totalDuration: string;
  avgSpeed: number;
  activeTrips: number;
}

export interface TrackingSummaryReport {
  startDate: string;
  endDate: string;
  dateRange: string;
  stats: VehicleTripSummary;
  vehicleSummary: VehicleSummaryRow[];
  topEfficient: TopPerformer | null;
  mostActive: TopPerformer | null;
  longestDistance: TopPerformer | null;
  dailyActivity: DailyActivity[];
}

export interface FuelReportRow {
  fuelSensorId: number;
  sensorId: string;
  vehicleId: number;
  vehicleName: string;
  registrationNumber: string | null;
  fuelType: VehicleFuelType | null;
  tankCapacity: number;
  currentLiters: number | null;
  currentPercent: number | null;
  lastReading: string | null;
  fuelConsumed: number;
  distance: number;
  efficiency: number;
  costEstimate: number;
  levelStatus: FuelLevelStatus;
}

export interface FuelAlert {
  vehicleId: number;
  vehicle: string;
  registrationNumber: string | null;
  message: string;
  type: 'danger' | 'warning';
  levelPercent: number;
}

export interface MonthlyCost {
  yearMonth: string;
  month: string;
  fuel: number;
  cost: number;
}

export interface FuelTypeConsumption {
  fuelType: VehicleFuelType;
  consumption: number;
}

export interface TrackingFuelReport {
  startDate: string;
  endDate: string;
  dateRange: string;
  currency: string;
  stats: VehicleTripSummary;
  fuelData: FuelReportRow[];
  fuelAlerts: FuelAlert[];
  dailyFuelConsumption: DailyActivity[];
  monthlyCosts: MonthlyCost[];
  fuelTypeDistribution: FuelTypeConsumption[];
}

// ---------------------------------------------------------------- option lists

export interface Option<T extends string = string> {
  value: T;
  label: string;
}

/** tracking_devices.device_type (PHP validation: teltonika, sino_track, other). */
export const DEVICE_TYPES: Option[] = [
  { value: 'teltonika', label: 'Teltonika GPS' },
  { value: 'sino_track', label: 'Sino Track GPS' },
  { value: 'other', label: 'Other' },
];

export const DEVICE_STATUSES: Option<TrackingDeviceStatus>[] = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
  { value: 'MAINTENANCE', label: 'Maintenance' },
];

/** fuel_sensors.sensor_type (PHP validation: analog, digital, can_bus). */
export const SENSOR_TYPES: Option[] = [
  { value: 'analog', label: 'Analog' },
  { value: 'digital', label: 'Digital' },
  { value: 'can_bus', label: 'CAN Bus' },
];

export const SENSOR_STATUSES: Option<FuelSensorStatus>[] = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
  { value: 'CALIBRATION_NEEDED', label: 'Calibration needed' },
];

export const TRIP_STATUSES: Option<VehicleTripStatus>[] = [
  { value: 'ONGOING', label: 'Ongoing' },
  { value: 'COMPLETED', label: 'Completed' },
  { value: 'INCOMPLETE', label: 'Incomplete' },
];
