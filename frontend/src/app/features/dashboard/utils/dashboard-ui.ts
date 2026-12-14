import { RecentActivityType, VehicleActivityStatus } from '../models/dashboard.models';

/** Bootstrap color for a value against two thresholds (PHP progress-bar colors). */
export function levelColor(value: number, good: number, warning: number, higherIsBetter = true): string {
  if (higherIsBetter) {
    return value >= good ? 'success' : value >= warning ? 'warning' : 'danger';
  }
  return value <= good ? 'success' : value <= warning ? 'warning' : 'danger';
}

/** Clamp a percentage for a progress bar width. */
export function clampPercent(value: number | null | undefined): number {
  const n = Number(value ?? 0);
  return Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 0;
}

/** Fleet activity status colors (PHP getVehicleActivities status_color). */
export const VEHICLE_ACTIVITY_COLORS: Record<VehicleActivityStatus, string> = {
  ON_TRIP: 'primary',
  MAINTENANCE: 'warning',
  MAINTENANCE_DUE: 'warning',
  AVAILABLE: 'success',
  IN_USE: 'info',
  OUT_OF_SERVICE: 'danger',
};

/** Recent activity icon (Bootstrap Icons) per type (PHP fa-truck, fa-user-plus, fa-car, fa-wrench). */
export const ACTIVITY_ICONS: Record<RecentActivityType, string> = {
  TRIP: 'truck',
  EMPLOYEE: 'person-plus',
  VEHICLE: 'car-front',
  CUSTOMER: 'person-plus',
  MAINTENANCE: 'wrench',
};

/** Recent activity badge color (PHP getRecentActivities color rules). */
export function activityColor(type: RecentActivityType, status: string | null): string {
  switch (type) {
    case 'TRIP':
      return status === 'COMPLETED' ? 'success' : status === 'SCHEDULED' ? 'info' : status === 'IN_PROGRESS' ? 'warning' : 'secondary';
    case 'MAINTENANCE':
      return status === 'COMPLETED' ? 'success' : status === 'IN_PROGRESS' ? 'warning' : status === 'PENDING' ? 'info' : 'secondary';
    case 'VEHICLE':
      return 'primary';
    default:
      return 'success';
  }
}

/**
 * Status palette for vehicle states (state, not identity): good / neutral / warning / critical.
 * Always shown with a text label, never color alone.
 */
export const VEHICLE_STATUS_HEX: Record<string, string> = {
  AVAILABLE: '#0aac23',
  IN_USE: '#257de0',
  MAINTENANCE: '#fbb315',
  OUT_OF_SERVICE: '#dc3c3d',
};

const RELATIVE = new Intl.RelativeTimeFormat('en', { numeric: 'auto' });
const UNITS: [Intl.RelativeTimeFormatUnit, number][] = [
  ['year', 365 * 24 * 3600],
  ['month', 30 * 24 * 3600],
  ['week', 7 * 24 * 3600],
  ['day', 24 * 3600],
  ['hour', 3600],
  ['minute', 60],
];

/** "3 hours ago" (PHP Carbon diffForHumans). */
export function timeAgo(iso: string | null | undefined, now: Date = new Date()): string {
  if (!iso) {
    return '';
  }
  const time = new Date(iso).getTime();
  if (Number.isNaN(time)) {
    return '';
  }
  const seconds = Math.round((time - now.getTime()) / 1000);
  for (const [unit, size] of UNITS) {
    if (Math.abs(seconds) >= size) {
      return RELATIVE.format(Math.trunc(seconds / size), unit);
    }
  }
  return 'just now';
}
