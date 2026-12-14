import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import {
  REQUISITION_STATUSES,
  REQUISITION_STATUS_LABELS,
  RequisitionDto,
  requisitionStatusColor,
  requisitionStatusLabel,
} from './requisition.models';
import { RequisitionService } from './requisition.service';

/** PHP workshop/requisitions/index (status filter, links to the approval queues). */
@Component({
  selector: 'app-requisition-list',
  imports: [RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, StatusBadgeComponent],
  templateUrl: './requisition-list.component.html',
})
export class RequisitionListComponent implements OnInit {
  private readonly requisitions = inject(RequisitionService);

  protected readonly list = new PagedList<RequisitionDto>((q) => this.requisitions.list(q), { sortBy: 'createdAt', direction: 'desc' });
  protected readonly statuses = REQUISITION_STATUSES;
  protected readonly statusLabels = REQUISITION_STATUS_LABELS;
  protected readonly statusColor = requisitionStatusColor;
  protected readonly statusLabel = requisitionStatusLabel;

  ngOnInit(): void {
    this.list.load();
  }
}
