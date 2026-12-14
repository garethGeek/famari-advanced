import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { JOB_CARD_PRIORITIES, JOB_CARD_STATUSES, JobCardDto, jobCardPriorityColor, jobCardStatusColor } from './job-card.models';
import { JobCardService } from './job-card.service';

/** PHP workshop/job-cards/index (with the status, priority and vehicle filters). */
@Component({
  selector: 'app-job-card-list',
  imports: [
    DatePipe,
    RouterLink,
    HumanizePipe,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
  ],
  templateUrl: './job-card-list.component.html',
})
export class JobCardListComponent implements OnInit {
  private readonly jobCards = inject(JobCardService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);

  protected readonly list = new PagedList<JobCardDto>((q) => this.jobCards.list(q), { sortBy: 'createdAt', direction: 'desc' });
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly statuses = JOB_CARD_STATUSES;
  protected readonly priorities = JOB_CARD_PRIORITIES;
  protected readonly statusColor = jobCardStatusColor;
  protected readonly priorityColor = jobCardPriorityColor;

  ngOnInit(): void {
    this.list.load();
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
  }
}
