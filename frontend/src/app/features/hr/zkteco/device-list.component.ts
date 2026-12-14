import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { errorMessage } from '../../../core/utils/error.utils';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import {
  AttendanceSyncResult, DeviceHealth, DeviceHealthReport, DeviceStatistics, UserSyncResult, ZktecoDevice,
} from '../models/hr.models';
import { ZktecoDeviceService } from '../services/zkteco-device.service';
import { timeAgo } from '../utils/hr-format';
import { DeviceSyncModalComponent } from './device-sync-modal.component';
import { DeviceUsersModalComponent } from './device-users-modal.component';
import { SYNC_LOG_ICONS, SyncLog } from './sync-log';

const STATUS_REFRESH_MS = 60_000;

/** Health panel figures from the probes the statistics call already made (no second round of device checks). */
function reportFromStatistics(s: DeviceStatistics): DeviceHealthReport {
  const total = s.deviceDetails.length;
  return {
    devices: s.deviceDetails,
    totalChecked: total,
    online: s.onlineDevices,
    offline: s.offlineDevices,
    averageResponseTimeMs: s.averageResponseTimeMs,
    healthScore: total ? Math.round((s.onlineDevices * 100) / total) : 0,
  };
}

/**
 * PHP views settings/zkteco/index and hr/zkteco/index: device statistics, health panel, device cards
 * with their actions, real-time sync log, sync date-range dialog and Manage Users dialog.
 * Route: /hr/zkteco
 */
@Component({
  selector: 'app-device-list',
  imports: [
    DatePipe, RouterLink, PageHeaderComponent, LoadingComponent, EmptyStateComponent, StatCardComponent,
    DeviceSyncModalComponent, DeviceUsersModalComponent,
  ],
  templateUrl: './device-list.component.html',
})
export class DeviceListComponent implements OnInit {
  private readonly devicesApi = inject(ZktecoDeviceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly devices = signal<ZktecoDevice[]>([]);
  protected readonly loading = signal(true);
  protected readonly statistics = signal<DeviceStatistics | null>(null);
  protected readonly statsLoading = signal(false);
  protected readonly health = signal<DeviceHealthReport | null>(null);
  protected readonly healthLoading = signal(false);
  protected readonly healthCheckedAt = signal<string | null>(null);
  protected readonly showHealthDetails = signal(false);
  /** Device ids with an action running. */
  protected readonly busy = signal<Set<number>>(new Set());
  protected readonly syncingAll = signal(false);
  protected readonly syncDevice = signal<ZktecoDevice | null>(null);
  protected readonly usersDevice = signal<ZktecoDevice | null>(null);

  protected readonly log = new SyncLog();
  protected readonly logIcons = SYNC_LOG_ICONS;
  protected readonly timeAgo = timeAgo;

  /** Latest probe of each device (statistics call or health check, whichever ran last). */
  protected readonly healthById = computed(() => {
    const map = new Map<number, DeviceHealth>();
    for (const h of this.health()?.devices ?? []) {
      map.set(h.deviceId, h);
    }
    return map;
  });

  protected readonly issues = computed(() => (this.health()?.devices ?? []).filter((d) => !d.online || d.errors.length));

  ngOnInit(): void {
    this.loadDevices();
    // One probe of every device feeds the cards, the badges and the health panel
    this.loadStatistics(false);
    const timer = setInterval(() => this.loadStatistics(true), STATUS_REFRESH_MS);
    this.destroyRef.onDestroy(() => clearInterval(timer));
  }

  protected isBusy(id: number): boolean {
    return this.busy().has(id);
  }

  protected refreshStatus(): void {
    this.loadStatistics(false);
  }

  /** PHP refreshDeviceHealth: health check of all devices. */
  protected refreshHealth(): void {
    this.healthLoading.set(true);
    this.devicesApi.health().subscribe({
      next: (h) => {
        this.health.set(h);
        this.healthCheckedAt.set(new Date().toISOString());
        this.healthLoading.set(false);
      },
      error: (err) => {
        this.healthLoading.set(false);
        this.notify.httpError(err, 'Could not check device health.');
      },
    });
  }

  protected testConnection(d: ZktecoDevice): void {
    this.setBusy(d.id, true);
    this.log.add(`Testing connection to ${d.name} (${d.ipAddress}:${d.port})...`);
    this.devicesApi.testConnection(d.id).subscribe({
      next: (r) => {
        this.setBusy(d.id, false);
        const ms = r.responseTimeMs !== null ? ` in ${r.responseTimeMs} ms` : '';
        if (r.success) {
          this.notify.success(`${d.name}: ${r.message}`);
          this.log.add(`${d.name}: ${r.message}${ms}`, 'success');
        } else {
          this.notify.warning(`${d.name}: ${r.message}`);
          this.log.add(`${d.name}: ${r.message}`, 'error');
        }
      },
      error: (err) => this.failed(d, err),
    });
  }

  protected openSync(d: ZktecoDevice): void {
    this.syncDevice.set(d);
  }

  protected onSynced(r: AttendanceSyncResult): void {
    this.log.add(`${r.deviceName}: synced ${r.totalRecords} records (${r.newRecords} new, ${r.updatedRecords} updated, ${r.skippedRecords} skipped)`, 'success');
    for (const e of r.errors ?? []) {
      this.log.add(`${r.deviceName}: ${e}`, 'warning');
    }
    this.loadDevices(true);
  }

  protected onSyncFailed(message: string): void {
    this.log.add(message, 'error');
  }

  protected async syncAll(): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Sync all devices',
      message: 'Import the attendance of the last 30 days from every active device? This can take a while.',
      variant: 'primary',
      confirmText: 'Sync All',
    });
    if (!ok) {
      return;
    }
    this.syncingAll.set(true);
    this.log.add('Starting bulk sync for all devices...');
    this.devicesApi.syncAll().subscribe({
      next: (r) => {
        this.syncingAll.set(false);
        for (const d of r.results) {
          this.log.add(d.success ? `${d.deviceName}: ${d.message}` : `${d.deviceName}: ${d.message}`, d.success ? 'success' : 'error');
        }
        this.log.add(r.message, r.devicesFailed ? 'warning' : 'success');
        if (r.devicesFailed) {
          this.notify.warning(r.message);
        } else {
          this.notify.success(r.message);
        }
        this.loadDevices(true);
      },
      error: (err) => {
        this.syncingAll.set(false);
        this.log.add(`Bulk sync failed: ${errorMessage(err)}`, 'error');
        this.notify.httpError(err);
      },
    });
  }

  protected checkSync(): void {
    this.log.add('Checking sync status for all active devices...');
    this.devicesApi.syncStatus().subscribe({
      next: (rows) => {
        if (!rows.length) {
          this.log.add('No active devices.', 'warning');
        }
        for (const s of rows) {
          if (!s.online) {
            this.log.add(`${s.deviceName}: offline${s.error ? ' (' + s.error + ')' : ''}`, 'error');
            continue;
          }
          const users = `${s.usersOnDevice ?? '?'} users on device, ${s.usersInSystem} employees with credentials`;
          this.log.add(`${s.deviceName}: ${users}; ${s.todayRecords} records today; last sync ${timeAgo(s.lastSyncAt)}`,
            s.syncNeeded ? 'warning' : 'success');
          if (s.syncNeeded) {
            this.log.add(`${s.deviceName}: user sync recommended (use Push Users)`, 'warning');
          }
        }
      },
      error: (err) => {
        this.log.add(`Sync status check failed: ${errorMessage(err)}`, 'error');
        this.notify.httpError(err);
      },
    });
  }

  protected async pushUsers(d: ZktecoDevice): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Push users to device',
      message: `Write all active employees to ${d.name}? Missing biometric credentials are generated first.`,
      variant: 'primary',
      confirmText: 'Push Users',
    });
    if (!ok) {
      return;
    }
    this.setBusy(d.id, true);
    this.log.add(`Starting user sync to ${d.name}...`);
    this.devicesApi.syncUsers(d.id).subscribe({
      next: (r) => {
        this.setBusy(d.id, false);
        this.onUsersSynced(r);
        if (r.success) {
          this.notify.success(r.message);
        } else {
          this.notify.warning(r.message);
        }
      },
      error: (err) => this.failed(d, err),
    });
  }

  protected onUsersSynced(r: UserSyncResult): void {
    this.log.add(`${r.deviceName}: synced ${r.syncedCount} of ${r.totalUsers} users`, r.success ? 'success' : 'warning');
    for (const e of r.errors ?? []) {
      this.log.add(`${r.deviceName}: ${e}`, 'warning');
    }
    this.loadDevices(true);
  }

  protected async pullUsers(d: ZktecoDevice): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Import users from device',
      message: `Read the users stored on ${d.name} and update the card number and password of the matching employees (matched by biometric ID)?`,
      variant: 'primary',
      confirmText: 'Import Users',
    });
    if (!ok) {
      return;
    }
    this.setBusy(d.id, true);
    this.log.add(`Starting user import from ${d.name}...`);
    this.devicesApi.importUsers(d.id).subscribe({
      next: (r) => {
        this.setBusy(d.id, false);
        this.log.add(`${r.deviceName}: found ${r.totalDeviceUsers} users, updated ${r.updatedUsers} employees`, 'success');
        for (const u of r.unmatchedUsers.slice(0, 10)) {
          this.log.add(`${r.deviceName}: device user ${u.userId} (${u.name || 'no name'}) matches no employee`, 'warning');
        }
        if (r.unmatchedUsers.length > 10) {
          this.log.add(`${r.deviceName}: ${r.unmatchedUsers.length - 10} more unmatched users`, 'warning');
        }
        this.notify.success(r.message);
        this.loadDevices(true);
      },
      error: (err) => this.failed(d, err),
    });
  }

  protected async toggle(d: ZktecoDevice): Promise<void> {
    const action = d.isActive ? 'Disable' : 'Enable';
    const ok = await this.confirm.ask({
      title: `${action} device`,
      message: d.isActive
        ? `Disable ${d.name}? It is left out of "Sync All", status checks and the scheduled sync.`
        : `Enable ${d.name}?`,
      variant: d.isActive ? 'warning' : 'success',
      confirmText: action,
    });
    if (!ok) {
      return;
    }
    this.devicesApi.toggleStatus(d.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.loadDevices(true);
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  protected async remove(d: ZktecoDevice): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete device',
      message: `Delete ${d.name}? All attendance records imported from this device are deleted too. This action cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete Device',
    });
    if (!ok) {
      return;
    }
    this.devicesApi.delete(d.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.loadDevices();
        this.loadStatistics(true);
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private failed(d: ZktecoDevice, err: unknown): void {
    this.setBusy(d.id, false);
    this.log.add(`${d.name}: ${errorMessage(err)}`, 'error');
    this.notify.httpError(err);
  }

  private setBusy(id: number, on: boolean): void {
    this.busy.update((s) => {
      const next = new Set(s);
      if (on) {
        next.add(id);
      } else {
        next.delete(id);
      }
      return next;
    });
  }

  private loadDevices(quiet = false): void {
    if (!quiet) {
      this.loading.set(true);
    }
    this.devicesApi.all().subscribe({
      next: (d) => {
        this.devices.set(d);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the devices.');
      },
    });
  }

  private loadStatistics(quiet: boolean): void {
    if (this.statsLoading()) {
      return;
    }
    this.statsLoading.set(true);
    this.devicesApi.statistics().subscribe({
      next: (s) => {
        this.statistics.set(s);
        this.health.set(reportFromStatistics(s));
        this.healthCheckedAt.set(s.lastUpdated);
        this.statsLoading.set(false);
      },
      error: (err) => {
        this.statsLoading.set(false);
        if (!quiet) {
          this.notify.httpError(err, 'Could not check the devices.');
        }
      },
    });
  }
}
