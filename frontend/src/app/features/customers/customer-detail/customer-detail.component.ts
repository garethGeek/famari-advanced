import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { PageResponse } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { CustomerFormModalComponent } from '../customer-form/customer-form-modal.component';
import { CustomerDto, CustomerTripDto, CustomerTripStats } from '../models/customer.models';
import { CustomerService } from '../services/customer.service';

/** PHP customers/show.blade.php (with the Customer::total_trips / total_revenue accessors as stat cards). */
@Component({
  selector: 'app-customer-detail',
  imports: [
    DatePipe,
    RouterLink,
    PageHeaderComponent,
    LoadingComponent,
    StatCardComponent,
    StatusBadgeComponent,
    HumanizePipe,
    MoneyPipe,
    CustomerFormModalComponent,
  ],
  templateUrl: './customer-detail.component.html',
})
export class CustomerDetailComponent implements OnInit {
  /** Route parameter :id */
  readonly id = input.required<string>();

  private readonly customers = inject(CustomerService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  protected readonly customer = signal<CustomerDto | null>(null);
  protected readonly loadFailed = signal(false);
  protected readonly stats = signal<CustomerTripStats | null>(null);
  protected readonly trips = signal<PageResponse<CustomerTripDto> | null>(null);
  protected readonly tripsLoading = signal(true);
  protected readonly formOpen = signal(false);

  ngOnInit(): void {
    this.loadCustomer();
    const customerId = Number(this.id());
    this.customers.tripStats(customerId).subscribe({
      next: (s) => this.stats.set(s),
      error: (err) => this.notify.httpError(err, 'Could not load the trip totals.'),
    });
    this.customers.recentTrips(customerId, 5).subscribe({
      next: (page) => {
        this.trips.set(page);
        this.tripsLoading.set(false);
      },
      error: (err) => {
        this.tripsLoading.set(false);
        this.notify.httpError(err, 'Could not load the customer trips.');
      },
    });
  }

  protected onSaved(updated: CustomerDto): void {
    this.formOpen.set(false);
    this.customer.set(updated);
  }

  protected async remove(): Promise<void> {
    const c = this.customer();
    if (!c) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete customer',
      message: `Are you sure you want to delete ${c.name}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.customers.delete(c.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/customers']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadCustomer(): void {
    this.customers.get(this.id()).subscribe({
      next: (c) => this.customer.set(c),
      error: (err) => {
        this.loadFailed.set(true);
        this.notify.httpError(err, 'Could not load the customer.');
      },
    });
  }
}
