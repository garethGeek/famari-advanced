import { Component, effect, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NotificationService } from '../../../core/services/notification.service';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { AttendanceSyncResult, ZktecoDevice } from '../models/hr.models';
import { ZktecoDeviceService } from '../services/zkteco-device.service';
import { daysAgoIso, todayIso } from '../utils/hr-format';

/** "Sync Attendance Data" dialog with a date range (PHP hr/zkteco/index sync modal; default the last 30 days). */
@Component({
  selector: 'app-device-sync-modal',
  imports: [FormsModule, ModalComponent],
  template: `
    <app-modal [open]="!!device()" [title]="'Sync Attendance Data – ' + (device()?.name ?? '')" (closed)="closed.emit()">
      <p class="small text-muted">Punches recorded on the device between these dates are imported into attendance.
        Days already imported are updated (earliest check-in, latest check-out).</p>
      <div class="row g-3">
        <div class="col-6">
          <label class="form-label" for="sync-start">Start Date</label>
          <input id="sync-start" type="date" class="form-control" [(ngModel)]="startDate" [max]="endDate" />
        </div>
        <div class="col-6">
          <label class="form-label" for="sync-end">End Date</label>
          <input id="sync-end" type="date" class="form-control" [(ngModel)]="endDate" [min]="startDate" />
        </div>
      </div>
      <ng-container footer>
        <button type="button" class="btn btn-light border" (click)="closed.emit()" [disabled]="syncing()">Cancel</button>
        <button type="button" class="btn btn-primary" (click)="sync()" [disabled]="syncing()">
          @if (syncing()) { <span class="spinner-border spinner-border-sm me-1"></span> }
          <i class="bi bi-arrow-repeat me-1"></i>Sync Attendance
        </button>
      </ng-container>
    </app-modal>
  `,
})
export class DeviceSyncModalComponent {
  private readonly devices = inject(ZktecoDeviceService);
  private readonly notify = inject(NotificationService);

  readonly device = input<ZktecoDevice | null>(null);
  readonly closed = output<void>();
  readonly synced = output<AttendanceSyncResult>();
  /** Emitted when the request fails (for the sync log). */
  readonly failed = output<string>();

  protected readonly syncing = signal(false);
  protected startDate = daysAgoIso(30);
  protected endDate = todayIso();

  constructor() {
    effect(() => {
      if (this.device()) {
        this.startDate = daysAgoIso(30);
        this.endDate = todayIso();
      }
    });
  }

  protected sync(): void {
    const device = this.device();
    if (!device) {
      return;
    }
    if (!this.startDate || !this.endDate || this.endDate < this.startDate) {
      this.notify.warning('Choose a start date on or before the end date.');
      return;
    }
    this.syncing.set(true);
    this.devices.syncAttendance(device.id, { startDate: this.startDate, endDate: this.endDate }).subscribe({
      next: (r) => {
        this.syncing.set(false);
        this.notify.success(r.message);
        this.synced.emit(r);
        this.closed.emit();
      },
      error: (err) => {
        this.syncing.set(false);
        this.notify.httpError(err);
        this.failed.emit(err?.error?.description ?? 'Attendance sync failed');
      },
    });
  }
}
