import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { Vehicle } from '../models/vehicle.models';
import { VehicleService } from '../services/vehicle.service';
import { ExpiryState, expiryState } from '../utils/fleet-form.utils';

/** PHP view fleet/vehicles/show. Route: /fleet/vehicles/:id */
@Component({
  selector: 'app-vehicle-detail',
  imports: [
    DatePipe,
    DecimalPipe,
    RouterLink,
    HumanizePipe,
    MoneyPipe,
    PageHeaderComponent,
    LoadingComponent,
    StatCardComponent,
    StatusBadgeComponent,
  ],
  templateUrl: './vehicle-detail.component.html',
})
export class VehicleDetailComponent implements OnInit {
  private readonly vehicles = inject(VehicleService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  /** Route parameter. */
  readonly id = input.required<string>();

  protected readonly vehicle = signal<Vehicle | null>(null);
  protected readonly loading = signal(true);

  ngOnInit(): void {
    this.vehicles.get(this.id()).subscribe({
      next: (v) => {
        this.vehicle.set(v);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the vehicle.');
        this.router.navigate(['/fleet/vehicles']);
      },
    });
  }

  /** Insurance, registration and fitness expiry dates with their state. */
  protected readonly documents = computed<{ label: string; date: string | null; state: ExpiryState | null }[]>(() => {
    const v = this.vehicle();
    if (!v) {
      return [];
    }
    return [
      { label: 'Insurance Expiry', date: v.insuranceExpiry, state: expiryState(v.insuranceExpiry) },
      { label: 'Registration Expiry', date: v.registrationExpiry, state: expiryState(v.registrationExpiry) },
      { label: 'Fitness Expiry', date: v.fitnessExpiry, state: expiryState(v.fitnessExpiry) },
    ];
  });

  protected async remove(vehicle: Vehicle): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Confirm Delete',
      message: `Are you sure you want to delete vehicle ${vehicle.registrationNumber}? This action cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete Vehicle',
    });
    if (!ok) {
      return;
    }
    this.vehicles.delete(vehicle.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/fleet/vehicles']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
