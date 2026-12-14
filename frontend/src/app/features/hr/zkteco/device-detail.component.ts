import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import {
  ATTENDANCE_STATUSES, ATTENDANCE_STATUS_COLORS, ConnectionTestResult, DeviceInfo, DeviceRealTimeStatus, ZktecoDevice,
  ZktecoDeviceDetail, optionLabel,
} from '../models/hr.models';
import { ZktecoDeviceService } from '../services/zkteco-device.service';
import { timeAgo, timeHm } from '../utils/hr-format';
import { DeviceSyncModalComponent } from './device-sync-modal.component';

/** PHP view hr/zkteco/show (device information, recent attendance, statistics, connection status, actions). Route: /hr/zkteco/:id */
@Component({
  selector: 'app-device-detail',
  imports: [DatePipe, RouterLink, PageHeaderComponent, LoadingComponent, EmptyStateComponent, StatCardComponent, DeviceSyncModalComponent],
  templateUrl: './device-detail.component.html',
})
export class DeviceDetailComponent implements OnInit {
  private readonly devices = inject(ZktecoDeviceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly detail = signal<ZktecoDeviceDetail | null>(null);
  protected readonly loading = signal(true);
  protected readonly status = signal<DeviceRealTimeStatus | null>(null);
  protected readonly statusLoading = signal(false);
  protected readonly info = signal<DeviceInfo | null>(null);
  protected readonly infoLoading = signal(false);
  protected readonly testResult = signal<ConnectionTestResult | null>(null);
  protected readonly testing = signal(false);
  protected readonly syncDevice = signal<ZktecoDevice | null>(null);

  protected readonly statusColors = ATTENDANCE_STATUS_COLORS;
  protected readonly statusLabel = (s: string) => optionLabel(ATTENDANCE_STATUSES, s);
  protected readonly timeAgo = timeAgo;
  protected readonly timeHm = timeHm;

  ngOnInit(): void {
    this.load();
    this.checkStatus();
  }

  protected load(): void {
    this.devices.detail(this.id()).subscribe({
      next: (d) => {
        this.detail.set(d);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the device.');
        this.router.navigate(['/hr/zkteco']);
      },
    });
  }

  protected checkStatus(): void {
    this.statusLoading.set(true);
    this.devices.realTimeStatus(Number(this.id())).subscribe({
      next: (s) => {
        this.status.set(s);
        this.statusLoading.set(false);
      },
      error: (err) => {
        this.statusLoading.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected testConnection(): void {
    this.testing.set(true);
    this.testResult.set(null);
    this.devices.testConnection(Number(this.id())).subscribe({
      next: (r) => {
        this.testing.set(false);
        this.testResult.set(r);
      },
      error: (err) => {
        this.testing.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected readInfo(): void {
    this.infoLoading.set(true);
    this.devices.info(Number(this.id())).subscribe({
      next: (i) => {
        this.info.set(i);
        this.infoLoading.set(false);
        if (i.serialNumberMismatch) {
          this.notify.warning(`The device reports serial number ${i.serialNumber}, which differs from the saved one.`);
        }
      },
      error: (err) => {
        this.infoLoading.set(false);
        this.notify.httpError(err);
      },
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
    this.devices.delete(d.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/hr/zkteco']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
