import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { errorMessage } from '../utils/error.utils';

export type ToastType = 'success' | 'danger' | 'warning' | 'info';

export interface Toast {
  id: number;
  type: ToastType;
  message: string;
}

/** Toast messages shown at the top right (rendered by ToastContainerComponent in the root component). */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private nextId = 1;
  readonly toasts = signal<Toast[]>([]);

  success(message: string): void {
    this.show('success', message);
  }

  error(message: string): void {
    this.show('danger', message, 7000);
  }

  warning(message: string): void {
    this.show('warning', message, 6000);
  }

  info(message: string): void {
    this.show('info', message);
  }

  /**
   * Toast for an API error in a screen. Skips errors the error interceptor already showed
   * (no connection, 403, 5xx) so the user never sees the same message twice.
   */
  httpError(err: unknown, fallback?: string): void {
    if (err instanceof HttpErrorResponse && (err.status === 0 || err.status === 403 || err.status >= 500)) {
      return;
    }
    this.error(errorMessage(err, fallback));
  }

  dismiss(id: number): void {
    this.toasts.update((list) => list.filter((t) => t.id !== id));
  }

  private show(type: ToastType, message: string, timeout = 4000): void {
    const id = this.nextId++;
    this.toasts.update((list) => [...list, { id, type, message }]);
    setTimeout(() => this.dismiss(id), timeout);
  }
}
