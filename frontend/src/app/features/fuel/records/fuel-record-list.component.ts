import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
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
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { FUEL_RECORD_TYPES, FuelRecord, FuelRecordSummary } from '../models/fuel-record.models';
import { FuelRecordService } from '../services/fuel-record.service';

/** PHP view fuel/records/index (summary cards and records table). */
@Component({
  selector: 'app-fuel-record-list',
  imports: [
    DatePipe,
    DecimalPipe,
    RouterLink,
    HumanizePipe,
    MoneyPipe,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatCardComponent,
  ],
  templateUrl: './fuel-record-list.component.html',
})
export class FuelRecordListComponent implements OnInit {
  private readonly records = inject(FuelRecordService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<FuelRecord>((q) => this.records.list(q), { sortBy: 'fuelDate', direction: 'desc' });
  protected readonly summary = signal<FuelRecordSummary | null>(null);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly fuelTypes = FUEL_RECORD_TYPES;

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
  }

  protected async remove(record: FuelRecord): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete fuel record',
      message: `Are you sure you want to delete the fuel record of ${record.vehicleRegistrationNumber ?? 'this vehicle'} on ${record.fuelDate} (${record.liters} L)?`,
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
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.records.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
