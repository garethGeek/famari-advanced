import { DEVICE_TYPES, SENSOR_TYPES } from '../models/tracking.models';

/** 135 -> "2h 15m" (PHP VehicleTrip::getFormattedDurationAttribute). */
export function formatDuration(minutes: number | null | undefined): string {
  const total = Math.max(0, Math.floor(minutes ?? 0));
  return `${Math.floor(total / 60)}h ${total % 60}m`;
}

/** "sino_track" -> "Sino Track GPS". */
export function deviceTypeLabel(type: string | null | undefined): string {
  return DEVICE_TYPES.find((t) => t.value === type)?.label ?? (type ?? '');
}

export function sensorTypeLabel(type: string | null | undefined): string {
  return SENSOR_TYPES.find((t) => t.value === type)?.label ?? (type ?? '');
}

/** Bootstrap color of a fuel level bar (PHP fuel report: >50 green, >25 amber, else red). */
export function fuelLevelColor(percent: number | null | undefined): string {
  const p = percent ?? 0;
  if (p > 50) {
    return 'success';
  }
  return p > 25 ? 'warning' : 'danger';
}

/** Text color of a km/L efficiency (PHP reports: >15 good, >10 fair, else poor). */
export function efficiencyClass(value: number | null | undefined): string {
  const v = value ?? 0;
  if (v > 15) {
    return 'text-success';
  }
  return v > 10 ? 'text-warning' : 'text-danger';
}

/** Clamp a percentage for a progress bar width. */
export function percentWidth(value: number | null | undefined): number {
  return Math.max(0, Math.min(100, Number(value ?? 0)));
}

/** OpenStreetMap page centred on a point (replaces the PHP Google Maps link). */
export function osmLink(lat: number | null | undefined, lng: number | null | undefined): string {
  return `https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}#map=16/${lat}/${lng}`;
}

/** Today as yyyy-MM-dd in local time. */
export function isoDate(date = new Date()): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

/** Local date-time as yyyy-MM-ddTHH:mm:ss (the API's LocalDateTime format). */
export function isoDateTime(date: Date): string {
  const h = String(date.getHours()).padStart(2, '0');
  const min = String(date.getMinutes()).padStart(2, '0');
  const s = String(date.getSeconds()).padStart(2, '0');
  return `${isoDate(date)}T${h}:${min}:${s}`;
}

/** Turns '' into null and trims text. */
export function blankToNull(value: string | null | undefined): string | null {
  const v = (value ?? '').trim();
  return v === '' ? null : v;
}

/** Number input value -> number or null. */
export function toNumberOrNull(value: unknown): number | null {
  if (value === null || value === undefined || value === '') {
    return null;
  }
  const n = Number(value);
  return Number.isFinite(n) ? n : null;
}
