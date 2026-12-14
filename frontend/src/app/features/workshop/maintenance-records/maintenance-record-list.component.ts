import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, SlicePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { MAINTENANCE_RECORD_TYPES } from '../models/maintenance-options';
import { MaintenanceRecordDto, MaintenanceRecordStats } from '../models/maintenance-record.models';
import { MaintenanceRecordService } from '../services/maintenance-record.service';
import { NextServiceBadgeComponent } from './next-service-badge.component';

/** PHP workshop/maintenance/index.blade.php (also the "Workshop Home"). */
@Component({
  selector: 'app-maintenance-record-list',
  imports: [
    DatePipe,
    SlicePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatCardComponent,
    MoneyPipe,
    NextServiceBadgeComponent,
  ],
  templateUrl: './maintenance-record-list.component.html',
})
export class MaintenanceRecordListComponent implements OnInit {
  private readonly records = inject(MaintenanceRecordService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<MaintenanceRecordDto>((q) => this.records.list(q), {
    sortBy: 'serviceDate',
    direction: 'desc',
  });
  protected readonly stats = signal<MaintenanceRecordStats | null>(null);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly types = MAINTENANCE_RECORD_TYPES;
  protected readonly today = new Date();

  ngOnInit(): void {
    this.list.load();
    this.loadStats();
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
  }

  protected async remove(record: MaintenanceRecordDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete maintenance record',
      message: `Are you sure you want to delete this maintenance record (${record.typeDisplay}, ${record.vehicleRegistrationNumber})?`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.records.delete(record.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadStats();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadStats(): void {
    this.records.stats().subscribe({
      next: (s) => this.stats.set(s),
      error: (err) => this.notify.httpError(err, 'Could not load the summary.'),
    });
  }
}
