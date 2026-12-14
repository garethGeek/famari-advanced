import { Component, effect, inject, input, output, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { SyncEmployee, SyncEmployees, UserSyncResult, ZktecoDevice } from '../models/hr.models';
import { ZktecoDeviceService } from '../services/zkteco-device.service';
import { departmentLabel } from '../utils/departments';
import { timeAgo } from '../utils/hr-format';

/**
 * "Manage Users" dialog of a device (PHP manageEmployees / showEmployeesForSync): employees with their
 * device credentials, generate missing credentials, write one or all employees to the device.
 */
@Component({
  selector: 'app-device-users-modal',
  imports: [DatePipe, ModalComponent, LoadingComponent, EmptyStateComponent],
  template: `
    <app-modal [open]="!!device()" [title]="'Manage Users – ' + (device()?.name ?? '')" size="xl" (closed)="closed.emit()">
      @if (loading()) {
        <app-loading text="Loading employees…" />
      } @else if (data(); as d) {
        <div class="d-flex flex-wrap gap-3 mb-3 small">
          <span><span class="text-muted">Active employees:</span> <strong>{{ d.totalEmployees }}</strong></span>
          <span><span class="text-muted">With all credentials:</span> <strong>{{ d.withCredentials }}</strong></span>
          <span class="text-muted">Missing credentials are generated automatically when an employee is written to the device.</span>
        </div>
        @if (!d.employees.length) {
          <app-empty-state message="No active employees to sync." icon="people" />
        } @else {
          <div class="table-responsive" style="max-height: 55vh">
            <table class="table table-sm table-hover align-middle small mb-0">
              <thead>
                <tr>
                  <th>Employee</th>
                  <th>Department</th>
                  <th>Biometric ID</th>
                  <th>Card Number</th>
                  <th>Password</th>
                  <th>Last Device Sync</th>
                  <th class="table-actions">Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (e of d.employees; track e.id) {
                  <tr>
                    <td><span class="fw-semibold">{{ e.name }}</span><br /><small class="text-muted">{{ e.employeeNumber }}</small></td>
                    <td>{{ departmentLabel(e.department) }}</td>
                    <td>{{ e.biometricId ?? '—' }}</td>
                    <td>{{ e.cardNumber ?? '—' }}</td>
                    <td>
                      @if (e.hasDevicePassword) { <span class="badge text-bg-success">Set</span> }
                      @else { <span class="badge text-bg-secondary">Not set</span> }
                    </td>
                    <td [title]="e.lastDeviceSync ? (e.lastDeviceSync | date: 'medium') : ''">{{ timeAgo(e.lastDeviceSync) }}</td>
                    <td class="table-actions text-nowrap">
                      @if (e.missingCredentials.length) {
                        <button type="button" class="btn btn-sm btn-outline-secondary" [disabled]="busy()" (click)="generate(e)"
                          [title]="'Missing: ' + e.missingCredentials.join(', ')"><i class="bi bi-key me-1"></i>Generate</button>
                      }
                      <button type="button" class="btn btn-sm btn-outline-primary ms-1" [disabled]="busy()" (click)="addOne(e)" title="Write this employee to the device">
                        <i class="bi bi-upload me-1"></i>Add to Device
                      </button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      }
      <ng-container footer>
        <button type="button" class="btn btn-light border" (click)="closed.emit()">Close</button>
        <button type="button" class="btn btn-primary" [disabled]="busy() || !data()?.employees?.length" (click)="pushAll()">
          @if (busy()) { <span class="spinner-border spinner-border-sm me-1"></span> }
          <i class="bi bi-upload me-1"></i>Push All Users
        </button>
      </ng-container>
    </app-modal>
  `,
})
export class DeviceUsersModalComponent {
  private readonly devices = inject(ZktecoDeviceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  /** Device whose users are managed; null closes the dialog. */
  readonly device = input<ZktecoDevice | null>(null);
  readonly closed = output<void>();
  /** Result of every write to the device (for the sync log). */
  readonly synced = output<UserSyncResult>();

  protected readonly data = signal<SyncEmployees | null>(null);
  protected readonly loading = signal(false);
  protected readonly busy = signal(false);
  protected readonly departmentLabel = departmentLabel;
  protected readonly timeAgo = timeAgo;

  constructor() {
    effect(() => {
      const d = this.device();
      this.data.set(null);
      if (d) {
        this.load(d.id);
      }
    });
  }

  protected generate(e: SyncEmployee): void {
    this.busy.set(true);
    this.devices.generateCredentials(e.id).subscribe({
      next: (c) => {
        this.busy.set(false);
        this.notify.success(`Biometric credentials generated for ${c.employeeName}`);
        this.reload();
      },
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async addOne(e: SyncEmployee): Promise<void> {
    const device = this.device();
    if (!device) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Add employee to device',
      message: `Write ${e.name} to ${device.name}? Missing credentials are generated first.`,
      variant: 'primary',
      confirmText: 'Add to Device',
    });
    if (!ok) {
      return;
    }
    this.busy.set(true);
    this.devices.addEmployee(device.id, e.id).subscribe({
      next: (r) => this.done(r),
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async pushAll(): Promise<void> {
    const device = this.device();
    if (!device) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Push all users',
      message: `Write all ${this.data()?.totalEmployees ?? 0} active employees to ${device.name}? Existing device users with the same enrolment number are overwritten.`,
      variant: 'primary',
      confirmText: 'Push Users',
    });
    if (!ok) {
      return;
    }
    this.busy.set(true);
    this.devices.syncUsers(device.id).subscribe({
      next: (r) => this.done(r),
      error: (err) => {
        this.busy.set(false);
        this.notify.httpError(err);
      },
    });
  }

  private done(r: UserSyncResult): void {
    this.busy.set(false);
    if (r.success) {
      this.notify.success(r.message);
    } else {
      this.notify.warning(r.message);
    }
    this.synced.emit(r);
    this.reload();
  }

  private reload(): void {
    const d = this.device();
    if (d) {
      this.load(d.id, true);
    }
  }

  private load(deviceId: number, quiet = false): void {
    if (!quiet) {
      this.loading.set(true);
    }
    this.devices.employeesForSync(deviceId).subscribe({
      next: (res) => {
        this.data.set(res);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the employees.');
      },
    });
  }
}
