import { DatePipe } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { MapComponent } from '../../../shared/components/map/map.component';
import { MapMarker, MapPolyline, escapeHtml } from '../../../shared/components/map/map.models';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { GpsHistory, LivePosition } from '../models/tracking.models';
import { TimeAgoPipe } from '../pipes/time-ago.pipe';
import { LiveTrackingService } from '../services/live-tracking.service';
import { isoDateTime, percentWidth } from '../utils/tracking-utils';

const REFRESH_MS = 30_000;
const ONLINE_COLOR = '#1ab394';
const OFFLINE_COLOR = '#ed5565';
const ROUTE_HOURS = 24;

/** Live vehicle tracking map (PHP tracking/live.blade.php). */
@Component({
  selector: 'app-live-tracking',
  imports: [DatePipe, RouterLink, PageHeaderComponent, MapComponent, LoadingComponent, EmptyStateComponent, TimeAgoPipe],
  templateUrl: './live-tracking.component.html',
  styleUrl: './live-tracking.component.scss',
})
export class LiveTrackingComponent implements OnInit, OnDestroy {
  private readonly service = inject(LiveTrackingService);
  private readonly notify = inject(NotificationService);
  private readonly route = inject(ActivatedRoute);
  private readonly map = viewChild(MapComponent);

  /** Every device that is assigned to a vehicle, online or not. */
  protected readonly positions = signal<LivePosition[]>([]);
  protected readonly loading = signal(false);
  protected readonly loaded = signal(false);
  protected readonly autoRefresh = signal(true);
  protected readonly showOffline = signal(false);
  protected readonly selectedId = signal<number | null>(null);
  protected readonly lastRefresh = signal<Date | null>(null);
  protected readonly routeHistory = signal<GpsHistory | null>(null);
  protected readonly routeLoading = signal(false);
  protected readonly routeHours = ROUTE_HOURS;
  protected readonly percentWidth = percentWidth;

  protected readonly selected = computed(() => this.positions().find((p) => p.vehicleId === this.selectedId()) ?? null);
  protected readonly onlineCount = computed(() => this.positions().filter((p) => p.online).length);

  /** PHP shows online vehicles on the map; offline ones (last known position) only on request. */
  protected readonly markers = computed<MapMarker[]>(() => {
    const route = this.routeHistory();
    const selected = this.selected();
    const visible = route && selected ? [selected] : this.positions().filter((p) => p.online || this.showOffline() || p.vehicleId === this.selectedId());
    return visible
      .filter((p) => p.latitude !== null && p.longitude !== null)
      .map((p) => ({
        id: p.vehicleId ?? p.trackingDeviceId,
        lat: Number(p.latitude),
        lng: Number(p.longitude),
        color: p.online ? ONLINE_COLOR : OFFLINE_COLOR,
        label: `${p.registrationNumber} - ${p.speed ?? 0} km/h`,
        popup: this.popup(p),
      }));
  });

  protected readonly polylines = computed<MapPolyline[]>(() => {
    const route = this.routeHistory();
    if (!route || route.points.length < 2) {
      return [];
    }
    return [{ points: route.points.map((pt) => [Number(pt.latitude), Number(pt.longitude)] as [number, number]), color: '#0d6efd' }];
  });

  /** Fit the map to all vehicles until one is selected; then follow that vehicle (or fit its route). */
  protected readonly fitToData = computed(() => this.selectedId() === null || this.routeHistory() !== null);

  private timer?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    const vehicle = Number(this.route.snapshot.queryParamMap.get('vehicle'));
    if (vehicle > 0) {
      this.selectedId.set(vehicle);
    }
    this.load();
    this.startAutoRefresh();
  }

  ngOnDestroy(): void {
    this.stopAutoRefresh();
  }

  protected load(): void {
    this.loading.set(true);
    this.service.positions(false).subscribe({
      next: (list) => {
        this.positions.set(list.filter((p) => p.vehicleId !== null));
        this.loading.set(false);
        this.loaded.set(true);
        this.lastRefresh.set(new Date());
        this.followSelected();
      },
      error: (err) => {
        this.loading.set(false);
        this.loaded.set(true);
        this.notify.httpError(err, 'Could not load vehicle positions.');
      },
    });
  }

  protected toggleAutoRefresh(on: boolean): void {
    this.autoRefresh.set(on);
    if (on) {
      this.startAutoRefresh();
    } else {
      this.stopAutoRefresh();
    }
  }

  protected select(vehicleId: number | string | null): void {
    const id = vehicleId === null ? null : Number(vehicleId);
    if (id !== this.selectedId()) {
      this.routeHistory.set(null);
    }
    this.selectedId.set(id);
    // Wait for the markers to redraw before panning
    setTimeout(() => this.followSelected());
  }

  protected clearSelection(): void {
    this.routeHistory.set(null);
    this.selectedId.set(null);
  }

  /** Draws the selected vehicle's GPS track of the last 24 hours (GET /tracking/history). */
  protected toggleRoute(): void {
    const selected = this.selected();
    if (this.routeHistory()) {
      this.routeHistory.set(null);
      setTimeout(() => this.followSelected());
      return;
    }
    if (!selected?.vehicleId) {
      return;
    }
    const to = new Date();
    const from = new Date(to.getTime() - ROUTE_HOURS * 3600_000);
    this.routeLoading.set(true);
    this.service.history({ vehicleId: selected.vehicleId, from: isoDateTime(from), to: isoDateTime(to), validOnly: true }).subscribe({
      next: (h) => {
        this.routeLoading.set(false);
        if (h.points.length < 2) {
          this.notify.info(`No GPS track recorded for ${selected.registrationNumber} in the last ${ROUTE_HOURS} hours.`);
          return;
        }
        this.routeHistory.set(h);
      },
      error: (err) => {
        this.routeLoading.set(false);
        this.notify.httpError(err, 'Could not load the route.');
      },
    });
  }

  private followSelected(): void {
    const s = this.selected();
    if (s && !this.routeHistory() && s.latitude !== null && s.longitude !== null) {
      this.map()?.focus(Number(s.latitude), Number(s.longitude));
    }
  }

  private startAutoRefresh(): void {
    this.stopAutoRefresh();
    this.timer = setInterval(() => this.load(), REFRESH_MS);
  }

  private stopAutoRefresh(): void {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = undefined;
    }
  }

  private popup(p: LivePosition): string {
    const lines = [
      `<strong>${escapeHtml(p.registrationNumber)}</strong>`,
      `${escapeHtml(p.make)} ${escapeHtml(p.model)}`,
      `Speed: ${escapeHtml(p.speed ?? 0)} km/h`,
      p.lastUpdate ? `Updated: ${escapeHtml(new Date(p.lastUpdate).toLocaleString())}` : '',
      p.address ? `Address: ${escapeHtml(p.address)}` : '',
      p.fuelLevel !== null ? `Fuel: ${escapeHtml(Math.round(p.fuelLevel))}%` : '',
      p.ignition !== null ? `Ignition: ${p.ignition ? 'On' : 'Off'}` : '',
    ];
    return lines.filter((l) => l).join('<br>');
  }
}
