import { Pipe, PipeTransform } from '@angular/core';

/** "IN_PROGRESS" / "in_progress" / "inProgress" -> "In progress". */
export function humanize(value: string | null | undefined): string {
  if (!value) {
    return '';
  }
  const spaced = value
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/[_\-.]+/g, ' ')
    .trim()
    .toLowerCase();
  return spaced.charAt(0).toUpperCase() + spaced.slice(1);
}

@Pipe({ name: 'humanize' })
export class HumanizePipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    return humanize(value);
  }
}
