import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { FuelSensor, SENSOR_STATUSES, SENSOR_TYPES } from '../models/tracking.models';
import { TimeAgoPipe } from '../pipes/time-ago.pipe';
import { FuelSensorService } from '../services/fuel-sensor.service';
import { fuelLevelColor, percentWidth, sensorTypeLabel } from '../utils/tracking-utils';
import { FuelSensorFormModalComponent } from './fuel-sensor-form-modal.component';

/** Fuel level sensors (PHP tracking/fuel-sensors/index, create and edit views). */
@Component({
  selector: 'app-fuel-sensor-list',
  imports: [
    DatePipe,
    DecimalPipe,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    TimeAgoPipe,
    FuelSensorFormModalComponent,
  ],
  templateUrl: './fuel-sensor-list.component.html',
})
export class FuelSensorListComponent implements OnInit {
  private readonly sensors = inject(FuelSensorService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<FuelSensor>((q) => this.sensors.list(q), { sortBy: 'createdAt', direction: 'desc' });
  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly sensorTypes = SENSOR_TYPES;
  protected readonly statuses = SENSOR_STATUSES;
  protected readonly sensorTypeLabel = sensorTypeLabel;
  protected readonly fuelLevelColor = fuelLevelColor;
  protected readonly percentWidth = percentWidth;

  protected readonly formOpen = signal(false);
  protected readonly editing = signal<FuelSensor | null>(null);

  ngOnInit(): void {
    this.list.load();
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (err) => this.notify.httpError(err) });
    // ?add=1 opens the form (Add Sensor quick action on the dashboard)
    if (this.route.snapshot.queryParamMap.has('add')) {
      this.openCreate();
      this.router.navigate([], { relativeTo: this.route, queryParams: {}, replaceUrl: true });
    }
  }

  protected openCreate(): void {
    this.editing.set(null);
    this.formOpen.set(true);
  }

  protected openEdit(sensor: FuelSensor): void {
    this.editing.set(sensor);
    this.formOpen.set(true);
  }

  protected onSaved(): void {
    this.formOpen.set(false);
    this.list.load();
  }

  protected async remove(sensor: FuelSensor): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete fuel sensor',
      message: `Delete fuel sensor ${sensor.sensorId}${sensor.vehicleRegistrationNumber ? ' of ' + sensor.vehicleRegistrationNumber : ''}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.sensors.delete(sensor.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
