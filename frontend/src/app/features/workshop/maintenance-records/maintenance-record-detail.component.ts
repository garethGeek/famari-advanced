import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { MaintenanceRecordDto } from '../models/maintenance-record.models';
import { MaintenanceRecordService } from '../services/maintenance-record.service';
import { NextServiceBadgeComponent } from './next-service-badge.component';

/** PHP workshop/maintenance/show.blade.php (its empty "Maintenance History" box now lists the vehicle's records). */
@Component({
  selector: 'app-maintenance-record-detail',
  imports: [
    DatePipe,
    DecimalPipe,
    RouterLink,
    PageHeaderComponent,
    LoadingComponent,
    StatusBadgeComponent,
    HumanizePipe,
    MoneyPipe,
    NextServiceBadgeComponent,
  ],
  templateUrl: './maintenance-record-detail.component.html',
})
export class MaintenanceRecordDetailComponent implements OnInit {
  /** Route parameter :id */
  readonly id = input.required<string>();

  private readonly records = inject(MaintenanceRecordService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  protected readonly record = signal<MaintenanceRecordDto | null>(null);
  protected readonly loadFailed = signal(false);
  protected readonly history = signal<MaintenanceRecordDto[]>([]);

  ngOnInit(): void {
    this.records.get(this.id()).subscribe({
      next: (r) => {
        this.record.set(r);
        this.loadHistory(r);
      },
      error: (err) => {
        this.loadFailed.set(true);
        this.notify.httpError(err, 'Could not load the maintenance record.');
      },
    });
  }

  protected async remove(): Promise<void> {
    const r = this.record();
    if (!r) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete maintenance record',
      message: 'Are you sure you want to delete this maintenance record?',
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.records.delete(r.id).subscribe({
      next: (res) => {
        this.notify.success(res.description);
        this.router.navigate(['/workshop/maintenance']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadHistory(r: MaintenanceRecordDto): void {
    this.records.list({ vehicleId: r.vehicleId, size: 6, sortBy: 'serviceDate', direction: 'desc' }).subscribe({
      next: (page) => this.history.set((page.data ?? []).filter((h) => h.id !== r.id).slice(0, 5)),
      error: () => this.history.set([]),
    });
  }
}
