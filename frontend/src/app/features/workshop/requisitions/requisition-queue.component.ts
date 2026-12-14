import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { RequisitionApprovalService } from './requisition-approval.service';
import { RequisitionItemsTableComponent } from './requisition-items-table.component';
import { RequisitionDto } from './requisition.models';
import { ApprovalLevel, RequisitionService } from './requisition.service';

/**
 * PHP workshop/requisitions/manager-queue and head-queue. The level comes from the route data.
 */
@Component({
  selector: 'app-requisition-queue',
  imports: [DatePipe, RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, RequisitionItemsTableComponent],
  templateUrl: './requisition-queue.component.html',
})
export class RequisitionQueueComponent implements OnInit {
  /** Route data: which approval step this queue shows. */
  readonly level = input<ApprovalLevel>('manager');

  private readonly requisitions = inject(RequisitionService);
  private readonly approval = inject(RequisitionApprovalService);

  protected readonly list = new PagedList<RequisitionDto>((q) => this.requisitions.queue(this.level(), q), { size: 15 });
  protected readonly busyId = signal<number | null>(null);
  protected readonly isHead = computed(() => this.level() === 'head');
  protected readonly title = computed(() => (this.isHead() ? 'Head Approval Queue' : 'Manager Approval Queue'));
  protected readonly waiting = computed(() => this.list.page()?.totalElements ?? 0);

  ngOnInit(): void {
    this.list.load();
  }

  protected async approve(req: RequisitionDto): Promise<void> {
    this.busyId.set(req.id);
    const updated = await this.approval.approve(this.level(), req);
    this.busyId.set(null);
    if (updated) {
      this.list.load();
    }
  }

  protected async reject(req: RequisitionDto): Promise<void> {
    this.busyId.set(req.id);
    const updated = await this.approval.reject(this.level(), req);
    this.busyId.set(null);
    if (updated) {
      this.list.load();
    }
  }
}
