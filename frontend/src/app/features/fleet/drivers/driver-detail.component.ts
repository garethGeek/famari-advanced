import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { Driver } from '../models/driver.models';
import { DriverService } from '../services/driver.service';

/** PHP view fleet/drivers/show (details, trip history, quick actions). Route: /fleet/drivers/:id */
@Component({
  selector: 'app-driver-detail',
  imports: [DatePipe, RouterLink, HumanizePipe, PageHeaderComponent, LoadingComponent, EmptyStateComponent, StatusBadgeComponent],
  templateUrl: './driver-detail.component.html',
})
export class DriverDetailComponent implements OnInit {
  private readonly drivers = inject(DriverService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  /** Route parameter. */
  readonly id = input.required<string>();

  protected readonly driver = signal<Driver | null>(null);
  protected readonly loading = signal(true);

  ngOnInit(): void {
    this.drivers.get(this.id()).subscribe({
      next: (d) => {
        this.driver.set(d);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the driver.');
        this.router.navigate(['/fleet/drivers']);
      },
    });
  }

  protected moreTrips(d: Driver): number {
    return Math.max(0, (d.totalTrips ?? 0) - (d.recentTrips?.length ?? 0));
  }

  protected async remove(driver: Driver): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete driver',
      message: `Are you sure you want to delete driver ${driver.fullName}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.drivers.delete(driver.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/fleet/drivers']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
