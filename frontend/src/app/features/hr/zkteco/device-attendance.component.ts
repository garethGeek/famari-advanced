import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { ATTENDANCE_STATUSES, ATTENDANCE_STATUS_COLORS, Attendance, ZktecoDevice, optionLabel } from '../models/hr.models';
import { ZktecoDeviceService } from '../services/zkteco-device.service';
import { minutesToHm, timeAgo, timeHm } from '../utils/hr-format';
import { DeviceSyncModalComponent } from './device-sync-modal.component';

/** PHP view settings/zkteco/attendance (device information and its attendance records). Route: /hr/zkteco/:id/attendance */
@Component({
  selector: 'app-device-attendance',
  imports: [DatePipe, RouterLink, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, DeviceSyncModalComponent],
  templateUrl: './device-attendance.component.html',
})
export class DeviceAttendanceComponent implements OnInit {
  private readonly devices = inject(ZktecoDeviceService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly device = signal<ZktecoDevice | null>(null);
  protected readonly syncDevice = signal<ZktecoDevice | null>(null);
  protected readonly list = new PagedList<Attendance>((q) => this.devices.attendance(this.id(), q), { size: 50 });

  protected readonly statusColors = ATTENDANCE_STATUS_COLORS;
  protected readonly statusLabel = (s: string) => optionLabel(ATTENDANCE_STATUSES, s);
  protected readonly timeHm = timeHm;
  protected readonly timeAgo = timeAgo;
  protected readonly minutesToHm = minutesToHm;

  ngOnInit(): void {
    this.loadDevice();
    this.list.load();
  }

  protected onSynced(): void {
    this.loadDevice();
    this.list.load();
  }

  private loadDevice(): void {
    this.devices.get(this.id()).subscribe({
      next: (d) => this.device.set(d),
      error: (err) => {
        this.notify.httpError(err, 'Could not load the device.');
        this.router.navigate(['/hr/zkteco']);
      },
    });
  }
}
