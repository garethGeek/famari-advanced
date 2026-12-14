import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Lookup, PageQuery } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { TRIP_STATUSES, VehicleTrip, VehicleTripStatus, VehicleTripSummary } from '../models/tracking.models';
import { VehicleTripService } from '../services/vehicle-trip.service';
import { efficiencyClass, formatDuration } from '../utils/tracking-utils';
import { TripFormModalComponent } from './trip-form-modal.component';

/** Vehicle trips (PHP tracking/trips/index.blade.php). */
@Component({
  selector: 'app-trip-list',
  imports: [
    DatePipe,
    DecimalPipe,
    RouterLink,
    ReactiveFormsModule,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatCardComponent,
    StatusBadgeComponent,
    TripFormModalComponent,
  ],
  templateUrl: './trip-list.component.html',
})
export class TripListComponent implements OnInit {
  private readonly trips = inject(VehicleTripService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly list = new PagedList<VehicleTrip>((q) => this.trips.list(q), { sortBy: 'startTime', direction: 'desc' });
  protected readonly summary = signal<VehicleTripSummary | null>(null);
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly drivers = signal<Lookup[]>([]);
  protected readonly statuses = TRIP_STATUSES;
  protected readonly formatDuration = formatDuration;
  protected readonly efficiencyClass = efficiencyClass;
  protected readonly formOpen = signal(false);

  protected readonly filters = this.fb.group({
    vehicleId: this.fb.control<number | null>(null),
    driverId: this.fb.control<number | null>(null),
    startDate: [''],
    endDate: [''],
    status: this.fb.control<VehicleTripStatus | ''>(''),
  });

  ngOnInit(): void {
    const vehicleId = Number(this.route.snapshot.queryParamMap.get('vehicleId'));
    if (vehicleId > 0) {
      this.filters.patchValue({ vehicleId });
    }
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (err) => this.notify.httpError(err) });
    this.lookups.employees().subscribe({ next: (e) => this.drivers.set(e), error: (err) => this.notify.httpError(err) });
    this.applyFilters();
  }

  protected applyFilters(): void {
    const f = this.filters.getRawValue();
    const query: PageQuery = {
      vehicleId: f.vehicleId ?? undefined,
      driverId: f.driverId ?? undefined,
      startDate: f.startDate || undefined,
      endDate: f.endDate || undefined,
      status: f.status || undefined,
      page: 0,
    };
    this.list.patch(query);
    this.loadSummary();
  }

  protected resetFilters(): void {
    this.filters.reset({ vehicleId: null, driverId: null, startDate: '', endDate: '', status: '' });
    this.applyFilters();
  }

  protected onSaved(id: number): void {
    this.formOpen.set(false);
    this.router.navigate(['/tracking/trips', id]);
  }

  protected async remove(trip: VehicleTrip): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete trip',
      message: `Delete the trip of ${trip.vehicleRegistrationNumber ?? 'this vehicle'} started on ${new Date(trip.startTime).toLocaleString()}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.trips.delete(trip.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    const { page: _page, size: _size, sortBy: _sortBy, direction: _direction, ...filters } = this.list.query();
    this.trips.summary(filters).subscribe({
      next: (s) => this.summary.set(s),
      error: (err) => this.notify.httpError(err, 'Could not load the trip summary.'),
    });
  }
}
