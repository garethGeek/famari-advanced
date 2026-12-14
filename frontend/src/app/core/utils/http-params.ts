import { HttpParams } from '@angular/common/http';

/** Builds HttpParams from an object, skipping null, undefined and empty strings. */
export function toHttpParams(query: object | null | undefined): HttpParams {
  let params = new HttpParams();
  if (!query) {
    return params;
  }
  for (const [key, value] of Object.entries(query)) {
    if (value === null || value === undefined || value === '') {
      continue;
    }
    params = params.set(key, String(value));
  }
  return params;
}
