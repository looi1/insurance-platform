import { HttpErrorResponse } from '@angular/common/http';

/** Turns an API error into a message to show on screen. */
export function errorMessage(error: HttpErrorResponse): string {
  const fields = error.error?.errors as Record<string, string> | undefined;
  if (fields) {
    return Object.entries(fields)
      .map(([field, message]) => `${field}: ${message}`)
      .join(', ');
  }
  return error.error?.detail ?? 'Something went wrong. Please try again.';
}
