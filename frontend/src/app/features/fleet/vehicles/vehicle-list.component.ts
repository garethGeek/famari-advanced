import { Component, OnInit, inject } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { VEHICLE_FUEL_TYPES, VEHICLE_STATUSES, VEHICLE_TYPES, Vehicle } from '../models/vehicle.models';
import { VehicleService } from '../services/vehicle.service';

/** PHP view fleet/vehicles/index. */
@Component({
  selector: 'app-vehicle-list',
  imports: [
    DecimalPipe,
    RouterLink,
    HumanizePipe,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
  ],
  templateUrl: './vehicle-list.component.html',
})
export class VehicleListComponent implements OnInit {
  private readonly vehicles = inject(VehicleService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Vehicle>((q) => this.vehicles.list(q), { sortBy: 'createdAt', direction: 'desc' });
  protected readonly statuses = VEHICLE_STATUSES;
  protected readonly types = VEHICLE_TYPES;
  protected readonly fuelTypes = VEHICLE_FUEL_TYPES;

  ngOnInit(): void {
    this.list.load();
  }

  protected async remove(vehicle: Vehicle): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete vehicle',
      message: `Delete vehicle ${vehicle.registrationNumber} (${vehicle.make} ${vehicle.model})? This action cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.vehicles.delete(vehicle.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
