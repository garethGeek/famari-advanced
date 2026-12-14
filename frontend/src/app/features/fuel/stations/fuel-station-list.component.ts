import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { FUEL_STATION_SERVICES, FuelStation, FuelStationSummary } from '../models/fuel-station.models';
import { FuelStationService } from '../services/fuel-station.service';

/** PHP view fuel/stations/index (active stations, summary cards, table). */
@Component({
  selector: 'app-fuel-station-list',
  imports: [RouterLink, MoneyPipe, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, StatCardComponent],
  templateUrl: './fuel-station-list.component.html',
})
export class FuelStationListComponent implements OnInit {
  private readonly stations = inject(FuelStationService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  /** Active stations only, by name (PHP: where is_active = true order by name). */
  protected readonly list = new PagedList<FuelStation>((q) => this.stations.list(q), { sortBy: 'name', direction: 'asc', active: true });
  protected readonly summary = signal<FuelStationSummary | null>(null);

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected serviceLabel(value: string): string {
    return FUEL_STATION_SERVICES.find((s) => s.value === value)?.label ?? value;
  }

  protected async remove(station: FuelStation): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete fuel station',
      message: `Are you sure you want to delete the fuel station ${station.name} (${station.city})?`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.stations.delete(station.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.stations.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
