import { DEPARTMENTS, Option, optionLabel } from '../models/hr.models';

/** Department label ("hr" -> "Human Resources"); unknown values are shown as saved. */
export function departmentLabel(value: string | null | undefined): string {
  if (!value) {
    return '';
  }
  return optionLabel(DEPARTMENTS, value) || value;
}

/** The standard departments plus any other value already saved on employees. */
export function departmentOptions(saved: string[]): Option[] {
  const known = new Set(DEPARTMENTS.map((d) => d.value));
  const extra = saved.filter((d) => d && !known.has(d)).map((d) => ({ value: d, label: d }));
  return [...DEPARTMENTS, ...extra];
}
