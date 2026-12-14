/** Small helpers shared by the fleet and fuel forms. */

/** Today as yyyy-MM-dd in local time (for date inputs). */
export function todayIso(offsetDays = 0): string {
  const d = new Date();
  d.setDate(d.getDate() + offsetDays);
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${month}-${day}`;
}

/** '' and whitespace become null (optional text and date inputs). */
export function blankToNull(value: string | null | undefined): string | null {
  if (value === null || value === undefined) {
    return null;
  }
  const trimmed = value.trim();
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

export type ExpiryState = 'expired' | 'soon' | 'valid';

/** State of a document/licence expiry date: expired (today or earlier), soon (within `days`), valid. */
export function expiryState(date: string | null | undefined, days = 30): ExpiryState | null {
  if (!date) {
    return null;
  }
  const today = todayIso();
  if (date <= today) {
    return 'expired';
  }
  return date <= todayIso(days) ? 'soon' : 'valid';
}
