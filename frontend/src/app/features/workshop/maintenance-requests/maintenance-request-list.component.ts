import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, SlicePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { REQUEST_PRIORITIES, REQUEST_STATUSES, REQUEST_TYPES } from '../models/maintenance-options';
import { MaintenanceRequestDto, MaintenanceRequestStats } from '../models/maintenance-request.models';
import { MaintenanceRequestService } from '../services/maintenance-request.service';
import { PriorityBadgeComponent } from './priority-badge.component';

/** PHP workshop/requests/index.blade.php */
@Component({
  selector: 'app-maintenance-request-list',
  imports: [
    DatePipe,
    SlicePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatCardComponent,
    StatusBadgeComponent,
    PriorityBadgeComponent,
  ],
  templateUrl: './maintenance-request-list.component.html',
})
export class MaintenanceRequestListComponent implements OnInit {
  private readonly requests = inject(MaintenanceRequestService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);

  /** Default order: priority (urgent first), then newest (same as PHP). */
  protected readonly list = new PagedList<MaintenanceRequestDto>((q) => this.requests.list(q), {
    sortBy: 'priority',
    direction: 'desc',
  });
  protected readonly stats = signal<MaintenanceRequestStats | null>(null);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly priorities = REQUEST_PRIORITIES;
  protected readonly statuses = REQUEST_STATUSES;
  protected readonly types = REQUEST_TYPES;

  ngOnInit(): void {
    this.list.load();
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
    this.requests.stats().subscribe({
      next: (s) => this.stats.set(s),
      error: (err) => this.notify.httpError(err, 'Could not load the summary.'),
    });
  }
}
