import { Lookup } from '../../../core/models/api.models';

/** "2026-12-08T10:30:00" -> "2026-12-08T10:30" for <input type="datetime-local">. */
export function toDateTimeInput(value: string | null | undefined): string {
  return value ? value.slice(0, 16) : '';
}

/** "2026-12-08T10:30" -> "2026-12-08T10:30:00" (LocalDateTime for the API). */
export function toApiDateTime(value: string): string {
  return value.length === 16 ? `${value}:00` : value;
}

/** datetime-local value plus hours, in local time ("yyyy-MM-ddTHH:mm"). */
export function addHours(value: string, hours: number): string {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return '';
  }
  date.setHours(date.getHours() + hours);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

/** Dropdown text: "name - code" (code optional). */
export function lookupLabel(item: Lookup): string {
  return item.code ? `${item.name} - ${item.code}` : item.name;
}

/** Empty string / null -> null, otherwise a number. */
export function toNumberOrNull(value: string | number | null | undefined): number | null {
  if (value === null || value === undefined || value === '') {
    return null;
  }
  const n = Number(value);
  return Number.isFinite(n) ? n : null;
}
