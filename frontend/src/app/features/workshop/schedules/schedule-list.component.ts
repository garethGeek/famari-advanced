import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { SCHEDULE_PRIORITIES, SCHEDULE_STATUSES } from '../models/maintenance-options';
import { MaintenanceRecordDto } from '../models/maintenance-record.models';
import { MaintenanceScheduleDto } from '../models/maintenance-schedule.models';
import { MaintenanceRecordService } from '../services/maintenance-record.service';
import { MaintenanceScheduleService } from '../services/maintenance-schedule.service';

/** PHP workshop/schedules/index.blade.php: scheduled maintenance + upcoming services from maintenance records. */
@Component({
  selector: 'app-schedule-list',
  imports: [
    DatePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    HumanizePipe,
    MoneyPipe,
  ],
  templateUrl: './schedule-list.component.html',
})
export class ScheduleListComponent implements OnInit {
  private readonly schedules = inject(MaintenanceScheduleService);
  private readonly records = inject(MaintenanceRecordService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<MaintenanceScheduleDto>((q) => this.schedules.list(q), {
    sortBy: 'scheduledDate',
    direction: 'asc',
  });
  protected readonly upcoming = signal<MaintenanceRecordDto[]>([]);
  protected readonly upcomingLoading = signal(true);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly priorities = SCHEDULE_PRIORITIES;
  protected readonly statuses = SCHEDULE_STATUSES;

  ngOnInit(): void {
    this.list.load();
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
    this.records.upcoming().subscribe({
      next: (u) => {
        this.upcoming.set(u);
        this.upcomingLoading.set(false);
      },
      error: (err) => {
        this.upcomingLoading.set(false);
        this.notify.httpError(err, 'Could not load the upcoming services.');
      },
    });
  }

  protected async remove(schedule: MaintenanceScheduleDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete schedule',
      message: `Delete this schedule (${schedule.vehicleRegistrationNumber}, ${schedule.scheduleType.replace(/_/g, ' ')})?`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.schedules.delete(schedule.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
