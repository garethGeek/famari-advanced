import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { DRIVER_STATUSES, DRIVER_TYPES, Driver, DriverStats, LicenseExpiryAlert } from '../models/driver.models';
import { DriverService } from '../services/driver.service';
import { FleetAlertService } from '../services/fleet-alert.service';
import { LicenseExpiryAlertComponent } from './license-expiry-alert.component';

/** PHP view fleet/drivers/index (summary cards, licence alert, filters, table). */
@Component({
  selector: 'app-driver-list',
  imports: [
    DatePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatCardComponent,
    StatusBadgeComponent,
    LicenseExpiryAlertComponent,
  ],
  templateUrl: './driver-list.component.html',
})
export class DriverListComponent implements OnInit {
  private readonly drivers = inject(DriverService);
  private readonly alerts = inject(FleetAlertService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Driver>((q) => this.drivers.list(q), { sortBy: 'createdAt', direction: 'desc' });
  protected readonly stats = signal<DriverStats | null>(null);
  protected readonly alert = signal<LicenseExpiryAlert | null>(null);

  protected readonly statuses = DRIVER_STATUSES;
  protected readonly types = DRIVER_TYPES;

  protected readonly searchText = signal('');
  protected readonly statusFilter = signal('');
  protected readonly typeFilter = signal('');
  protected readonly expiringOnly = signal(false);

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected onSearch(term: string): void {
    this.searchText.set(term);
    this.list.search(term);
  }

  protected onStatus(value: string): void {
    this.statusFilter.set(value);
    this.list.setFilter('status', value);
  }

  protected onType(value: string): void {
    this.typeFilter.set(value);
    this.list.setFilter('type', value);
  }

  /** "View Details" of the licence alert / "Expiring Soon" card. */
  protected showExpiring(): void {
    this.expiringOnly.set(true);
    this.list.setFilter('expiring', true);
  }

  protected clearFilters(): void {
    this.searchText.set('');
    this.statusFilter.set('');
    this.typeFilter.set('');
    this.expiringOnly.set(false);
    this.list.patch({ search: undefined, status: undefined, type: undefined, expiring: undefined, page: 0 });
  }

  protected hasFilters(): boolean {
    return !!(this.searchText() || this.statusFilter() || this.typeFilter() || this.expiringOnly());
  }

  protected async remove(driver: Driver): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete driver',
      message: `Are you sure you want to delete driver ${driver.fullName} (licence ${driver.licenseNumber})? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.drivers.delete(driver.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.drivers.stats().subscribe({ next: (s) => this.stats.set(s), error: (e) => this.notify.httpError(e) });
    this.alerts.licenseExpiry().subscribe({ next: (a) => this.alert.set(a), error: (e) => this.notify.httpError(e) });
  }
}
