import { Pipe, PipeTransform } from '@angular/core';

/** "2026-12-08T10:00:00" -> "5 minutes ago" (PHP Carbon diffForHumans). Empty input gives the fallback. */
export function timeAgo(value: string | Date | null | undefined, fallback = 'Never'): string {
  if (!value) {
    return fallback;
  }
  const time = value instanceof Date ? value.getTime() : new Date(value).getTime();
  if (!Number.isFinite(time)) {
    return fallback;
  }
  const seconds = Math.round((Date.now() - time) / 1000);
  const future = seconds < 0;
  const s = Math.abs(seconds);
  const units: [number, string][] = [
    [31536000, 'year'],
    [2592000, 'month'],
    [604800, 'week'],
    [86400, 'day'],
    [3600, 'hour'],
    [60, 'minute'],
  ];
  for (const [size, name] of units) {
    if (s >= size) {
      const n = Math.floor(s / size);
      const text = `${n} ${name}${n === 1 ? '' : 's'}`;
      return future ? `in ${text}` : `${text} ago`;
    }
  }
  return future ? 'in a few seconds' : 'just now';
}

@Pipe({ name: 'timeAgo' })
export class TimeAgoPipe implements PipeTransform {
  transform(value: string | Date | null | undefined, fallback = 'Never'): string {
    return timeAgo(value, fallback);
  }
}
