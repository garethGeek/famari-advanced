import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { JOURNAL_REFERENCE_TYPES, JournalEntry, JournalStats } from '../models/accounting.models';
import { JournalEntryService } from '../services/journal-entry.service';

/** Entries created by other screens; the API does not let them be reversed here. */
const SYSTEM_REFERENCE_TYPES = ['reversal', 'depreciation', 'bank_transaction'];

/** PHP view accounting/journal-entries/index (table with post/delete; reverse added for posted entries). Route: /accounting/journal-entries */
@Component({
  selector: 'app-journal-entry-list',
  imports: [DatePipe, RouterLink, MoneyPipe, HumanizePipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, StatCardComponent],
  templateUrl: './journal-entry-list.component.html',
})
export class JournalEntryListComponent implements OnInit {
  private readonly journals = inject(JournalEntryService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<JournalEntry>((q) => this.journals.list(q), { sortBy: 'transactionDate', direction: 'desc', size: 25 });
  protected readonly stats = signal<JournalStats | null>(null);
  protected readonly busyId = signal<number | null>(null);
  protected readonly referenceTypes = [
    ...JOURNAL_REFERENCE_TYPES,
    { value: 'reversal', label: 'Reversal' },
    { value: 'depreciation', label: 'Depreciation' },
    { value: 'bank_transaction', label: 'Bank Transaction' },
  ];

  ngOnInit(): void {
    this.list.load();
    this.loadStats();
  }

  protected statusColor(status: string): string {
    return status === 'POSTED' ? 'success' : status === 'DRAFT' ? 'warning' : 'danger';
  }

  protected canReverse(e: JournalEntry): boolean {
    return e.status === 'POSTED' && !SYSTEM_REFERENCE_TYPES.includes(e.referenceType ?? '');
  }

  protected async post(e: JournalEntry): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Post journal entry',
      message: `Post ${e.journalNumber} (${e.totalDebit.toFixed(2)})? Posted entries update the account balances and can no longer be edited or deleted.`,
      confirmText: 'Post',
      variant: 'success',
    });
    if (ok) {
      this.run(e.id, this.journals.post(e.id));
    }
  }

  protected async reverse(e: JournalEntry): Promise<void> {
    const reason = await this.confirm.prompt({
      title: 'Reverse journal entry',
      message: `Reverse ${e.journalNumber}? An opposite entry is posted today and the original is marked reversed.`,
      inputLabel: 'Reason',
      inputRequired: true,
      confirmText: 'Reverse',
      variant: 'warning',
    });
    if (reason) {
      this.run(e.id, this.journals.reverse(e.id, reason.trim()));
    }
  }

  protected async remove(e: JournalEntry): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete journal entry',
      message: `Are you sure you want to delete draft ${e.journalNumber}?`,
      confirmText: 'Delete',
      variant: 'danger',
    });
    if (ok) {
      this.run(e.id, this.journals.delete(e.id));
    }
  }

  private run(id: number, request: Observable<ApiResponse<unknown>>): void {
    this.busyId.set(id);
    request.subscribe({
      next: (r) => {
        this.busyId.set(null);
        this.notify.success(r.description);
        this.list.load();
        this.loadStats();
      },
      error: (err) => {
        this.busyId.set(null);
        this.notify.httpError(err);
      },
    });
  }

  private loadStats(): void {
    this.journals.stats().subscribe({ next: (s) => this.stats.set(s), error: (e) => this.notify.httpError(e) });
  }
}
