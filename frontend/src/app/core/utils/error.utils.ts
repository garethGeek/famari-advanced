import { HttpErrorResponse } from '@angular/common/http';
import { ErrorResponse } from '../models/api.models';

/** The API error body, when the error came from the API. */
export function apiError(err: unknown): ErrorResponse | null {
  if (err instanceof HttpErrorResponse && err.error && typeof err.error === 'object' && 'code' in err.error) {
    return err.error as ErrorResponse;
  }
  return null;
}

/** A readable message for any HTTP error. */
export function errorMessage(err: unknown, fallback = 'Something went wrong. Please try again.'): string {
  const body = apiError(err);
  if (body?.description) {
    return body.description;
  }
  if (err instanceof HttpErrorResponse && err.status === 0) {
    return 'Cannot reach the server. Check your connection.';
  }
  return fallback;
}

/** Server-side field errors keyed by field name (for showing under inputs). */
export function fieldErrors(err: unknown): Record<string, string> {
  const out: Record<string, string> = {};
  for (const e of apiError(err)?.errors ?? []) {
    if (e.field && !out[e.field]) {
      out[e.field] = e.message;
    }
  }
  return out;
}
