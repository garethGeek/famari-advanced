import { signal } from '@angular/core';

export type SyncLogType = 'info' | 'success' | 'warning' | 'error';

export interface SyncLogEntry {
  time: Date;
  type: SyncLogType;
  message: string;
}

/** Messages of the "Real-time Sync Status" panel (newest first, at most 100). */
export class SyncLog {
  readonly entries = signal<SyncLogEntry[]>([]);

  add(message: string, type: SyncLogType = 'info'): void {
    this.entries.update((list) => [{ time: new Date(), type, message }, ...list].slice(0, 100));
  }

  clear(): void {
    this.entries.set([]);
  }
}

export const SYNC_LOG_ICONS: Record<SyncLogType, string> = {
  info: 'bi-info-circle text-info',
  success: 'bi-check-circle text-success',
  warning: 'bi-exclamation-triangle text-warning',
  error: 'bi-x-circle text-danger',
};
