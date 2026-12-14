import { Lookup } from '../../../core/models/api.models';

/** Small helpers of the finance forms (local copy; the fleet feature has similar ones). */

/** Today (or today + offsetDays) as yyyy-MM-dd in local time, for date inputs. */
export function todayIso(offsetDays = 0): string {
  const d = new Date();
  d.setDate(d.getDate() + offsetDays);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

/** yyyy-MM-dd plus a number of days. */
export function addDaysIso(date: string, days: number): string {
  const [y, m, d] = date.split('-').map(Number);
  const out = new Date(y, m - 1, d + days);
  return `${out.getFullYear()}-${String(out.getMonth() + 1).padStart(2, '0')}-${String(out.getDate()).padStart(2, '0')}`;
}

/** '' and whitespace become null. */
export function blankToNull(value: string | null | undefined): string | null {
  if (value === null || value === undefined) {
    return null;
  }
  const trimmed = String(value).trim();
  return trimmed === '' ? null : trimmed;
}

/** Empty number inputs give null or NaN: both become null. */
export function numberOrNull(value: number | string | null | undefined): number | null {
  if (value === null || value === undefined || value === '') {
    return null;
  }
  const n = Number(value);
  return Number.isFinite(n) ? n : null;
}

/** Number or 0. */
export function num(value: number | string | null | undefined): number {
  return numberOrNull(value) ?? 0;
}

/** Rounded to 2 decimals (money). */
export function round2(value: number): number {
  return Math.round((value + Number.EPSILON) * 100) / 100;
}

/** Keeps the record's current value in a dropdown even if the lookup filter left it out. */
export function withCurrent(items: Lookup[], id: number | null | undefined, name: string | null | undefined): Lookup[] {
  if (id === null || id === undefined || items.some((i) => i.id === id)) {
    return items;
  }
  return [{ id, name: name ?? `#${id}` }, ...items];
}
