import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { TripDto } from '../models/trip.models';
import { TripService } from '../services/trip.service';

/** PHP trips/show.blade.php */
@Component({
  selector: 'app-trip-detail',
  imports: [DatePipe, DecimalPipe, RouterLink, PageHeaderComponent, LoadingComponent, StatusBadgeComponent, HumanizePipe, MoneyPipe],
  templateUrl: './trip-detail.component.html',
})
export class TripDetailComponent implements OnInit {
  /** Route parameter :id */
  readonly id = input.required<string>();

  private readonly trips = inject(TripService);
  private readonly notify = inject(NotificationService);

  protected readonly trip = signal<TripDto | null>(null);
  protected readonly loadFailed = signal(false);

  ngOnInit(): void {
    this.trips.get(this.id()).subscribe({
      next: (t) => this.trip.set(t),
      error: (err) => {
        this.loadFailed.set(true);
        this.notify.httpError(err, 'Could not load the trip.');
      },
    });
  }
}
