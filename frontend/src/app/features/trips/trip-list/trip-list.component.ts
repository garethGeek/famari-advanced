import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { TRIP_STATUSES, TripDto } from '../models/trip.models';
import { TripService } from '../services/trip.service';

/** PHP trips/index.blade.php */
@Component({
  selector: 'app-trip-list',
  imports: [
    DatePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    HumanizePipe,
    MoneyPipe,
  ],
  templateUrl: './trip-list.component.html',
})
export class TripListComponent implements OnInit {
  private readonly trips = inject(TripService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly statuses = TRIP_STATUSES;
  protected readonly list = new PagedList<TripDto>((q) => this.trips.list(q), { sortBy: 'createdAt', direction: 'desc' });

  ngOnInit(): void {
    this.list.load();
  }

  protected async remove(trip: TripDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete trip',
      message: `Are you sure you want to delete trip ${trip.tripNumber} (${trip.route})? This cannot be undone.`,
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
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
