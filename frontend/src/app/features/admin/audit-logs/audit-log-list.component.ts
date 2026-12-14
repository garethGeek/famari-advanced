import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { AuditLogDto } from '../models/admin.models';
import { AuditLogService } from '../services/audit-log.service';

@Component({
  selector: 'app-audit-log-list',
  imports: [DatePipe, HumanizePipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, ModalComponent],
  template: `
    <app-page-header title="Audit Logs" subtitle="Who did what, and when" [breadcrumbs]="[{ label: 'Admin' }, { label: 'Audit logs' }]" />
    <div class="card">
      <div class="card-body border-bottom">
        <div class="row g-2">
          <div class="col-md-4">
            <input type="search" class="form-control" placeholder="Search action, details, user" (input)="list.search($any($event.target).value)" aria-label="Search" />
          </div>
          <div class="col-md-2">
            <input type="date" class="form-control" (change)="list.setFilter('from', $any($event.target).value)" aria-label="From date" />
          </div>
          <div class="col-md-2">
            <input type="date" class="form-control" (change)="list.setFilter('to', $any($event.target).value)" aria-label="To date" />
          </div>
        </div>
      </div>
      @if (list.loading() && !list.items().length) {
        <app-loading />
      } @else if (!list.items().length) {
        <app-empty-state message="No audit entries found." icon="clock-history" />
      } @else {
        <div class="table-responsive">
          <table class="table table-hover table-sm mb-0">
            <thead>
              <tr>
                <th>When</th>
                <th>User</th>
                <th>Action</th>
                <th>Details</th>
                <th>Record</th>
                <th>IP</th>
              </tr>
            </thead>
            <tbody>
              @for (log of list.items(); track log.id) {
                <tr class="cursor-pointer" (click)="selected.set(log)">
                  <td class="small text-nowrap">{{ log.createdAt | date: 'short' }}</td>
                  <td class="small">{{ log.userName ?? 'System' }}</td>
                  <td><span class="badge text-bg-light border">{{ log.action | humanize }}</span></td>
                  <td class="small text-truncate" style="max-width: 360px">{{ log.details }}</td>
                  <td class="small text-muted">{{ log.modelType ? log.modelType + ' #' + log.modelId : '' }}</td>
                  <td class="small text-muted">{{ log.ipAddress }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
      <div class="card-footer bg-white">
        <app-pagination [page]="list.page()" (pageChange)="list.goTo($event)" />
      </div>
    </div>

    <app-modal [open]="!!selected()" title="Audit entry" size="lg" (closed)="selected.set(null)">
      @if (selected(); as s) {
        <dl class="row small detail-list">
          <dt class="col-sm-3">When</dt>
          <dd class="col-sm-9">{{ s.createdAt | date: 'medium' }}</dd>
          <dt class="col-sm-3">User</dt>
          <dd class="col-sm-9">{{ s.userName ?? 'System' }} {{ s.userEmail ? '(' + s.userEmail + ')' : '' }}</dd>
          <dt class="col-sm-3">Action</dt>
          <dd class="col-sm-9">{{ s.action }}</dd>
          <dt class="col-sm-3">Details</dt>
          <dd class="col-sm-9">{{ s.details }}</dd>
          <dt class="col-sm-3">Record</dt>
          <dd class="col-sm-9">{{ s.modelType ? s.modelType + ' #' + s.modelId : '—' }}</dd>
          <dt class="col-sm-3">URL</dt>
          <dd class="col-sm-9 text-break">{{ s.url ?? '—' }}</dd>
          <dt class="col-sm-3">IP / agent</dt>
          <dd class="col-sm-9 text-break">{{ s.ipAddress }} · {{ s.userAgent }}</dd>
        </dl>
        @if (s.oldValues || s.newValues) {
          <div class="row g-2">
            <div class="col-md-6">
              <div class="small fw-semibold mb-1">Before</div>
              <pre class="bg-light p-2 small rounded mb-0">{{ pretty(s.oldValues) }}</pre>
            </div>
            <div class="col-md-6">
              <div class="small fw-semibold mb-1">After</div>
              <pre class="bg-light p-2 small rounded mb-0">{{ pretty(s.newValues) }}</pre>
            </div>
          </div>
        }
      }
      <ng-container footer>
        <button type="button" class="btn btn-light" (click)="selected.set(null)">Close</button>
      </ng-container>
    </app-modal>
  `,
})
export class AuditLogListComponent implements OnInit {
  private readonly logs = inject(AuditLogService);
  protected readonly list = new PagedList<AuditLogDto>((q) => this.logs.list(q), { size: 50 });
  protected readonly selected = signal<AuditLogDto | null>(null);

  ngOnInit(): void {
    this.list.load();
  }

  protected pretty(json: string | null): string {
    if (!json) {
      return '—';
    }
    try {
      return JSON.stringify(JSON.parse(json), null, 2);
    } catch {
      return json;
    }
  }
}
