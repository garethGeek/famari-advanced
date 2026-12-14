import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { MapComponent } from '../../../shared/components/map/map.component';
import { MapMarker, MapPolyline, escapeHtml } from '../../../shared/components/map/map.models';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { VehicleTripDetail } from '../models/tracking.models';
import { VehicleTripService } from '../services/vehicle-trip.service';
import { efficiencyClass, formatDuration, osmLink } from '../utils/tracking-utils';

/** Number of GPS points listed under the map (PHP showed the first 20). */
const POINTS_IN_TABLE = 20;

/** Trip details with its GPS route (PHP tracking/trips/show.blade.php). */
@Component({
  selector: 'app-trip-detail',
  imports: [DatePipe, DecimalPipe, RouterLink, PageHeaderComponent, LoadingComponent, EmptyStateComponent, MapComponent, StatusBadgeComponent],
  templateUrl: './trip-detail.component.html',
})
export class TripDetailComponent implements OnInit {
  private readonly trips = inject(VehicleTripService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  /** Route parameter (component input binding). */
  readonly id = input.required<string>();

  protected readonly detail = signal<VehicleTripDetail | null>(null);
  protected readonly loading = signal(true);
  protected readonly formatDuration = formatDuration;
  protected readonly efficiencyClass = efficiencyClass;
  protected readonly osmLink = osmLink;
  protected readonly pointsInTable = POINTS_IN_TABLE;

  protected readonly validRoute = computed(() => (this.detail()?.route ?? []).filter((p) => p.validFix));
  protected readonly tablePoints = computed(() => (this.detail()?.route ?? []).slice(0, POINTS_IN_TABLE));

  protected readonly polylines = computed<MapPolyline[]>(() => {
    const route = this.validRoute();
    return route.length > 1 ? [{ points: route.map((p) => [Number(p.latitude), Number(p.longitude)] as [number, number]), color: '#0d6efd', weight: 4 }] : [];
  });

  /** Start (green) and end (red) of the trip: GPS route ends, else the coordinates stored on the trip. */
  protected readonly markers = computed<MapMarker[]>(() => {
    const d = this.detail();
    if (!d) {
      return [];
    }
    const route = this.validRoute();
    const first = route[0];
    const last = route.length > 1 ? route[route.length - 1] : undefined;
    const t = d.trip;
    const markers: MapMarker[] = [];
    const startLat = first?.latitude ?? t.startLatitude;
    const startLng = first?.longitude ?? t.startLongitude;
    if (startLat !== null && startLng !== null) {
      markers.push({ id: 'start', lat: Number(startLat), lng: Number(startLng), color: '#1ab394', label: 'Start', popup: this.popup('Start', t.startTime, t.startAddress) });
    }
    const endLat = last?.latitude ?? t.endLatitude;
    const endLng = last?.longitude ?? t.endLongitude;
    if (t.endTime && endLat !== null && endLng !== null) {
      markers.push({ id: 'end', lat: Number(endLat), lng: Number(endLng), color: '#ed5565', label: 'End', popup: this.popup('End', t.endTime, t.endAddress) });
    }
    return markers;
  });

  ngOnInit(): void {
    this.trips.detail(this.id()).subscribe({
      next: (d) => {
        this.detail.set(d);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the trip.');
      },
    });
  }

  protected print(): void {
    window.print();
  }

  protected async remove(): Promise<void> {
    const trip = this.detail()?.trip;
    if (!trip) {
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Delete trip',
      message: `Delete this trip of ${trip.vehicleRegistrationNumber ?? 'the vehicle'}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.trips.delete(trip.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/tracking/trips']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private popup(title: string, time: string | null, address: string | null): string {
    const lines = [`<strong>${title}</strong>`, time ? escapeHtml(new Date(time).toLocaleString()) : '', address ? escapeHtml(address) : ''];
    return lines.filter((l) => l).join('<br>');
  }
}
