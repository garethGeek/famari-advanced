import { AfterViewInit, Component, ElementRef, OnDestroy, effect, input, output, viewChild } from '@angular/core';
import * as L from 'leaflet';
import { DEFAULT_CENTER, LatLng, MapMarker, MapPolyline } from './map.models';

// Leaflet's default pin images are copied to /leaflet by angular.json (assets).
L.Icon.Default.mergeOptions({
  iconUrl: 'leaflet/marker-icon.png',
  iconRetinaUrl: 'leaflet/marker-icon-2x.png',
  shadowUrl: 'leaflet/marker-shadow.png',
});

/**
 * Leaflet map with OpenStreetMap tiles.
 *   <app-map [markers]="markers()" [polylines]="routes()" height="480px" (markerClick)="select($event)" />
 *   <app-map [pickable]="true" [markers]="picked()" (mapClick)="setLocation($event)" />
 */
@Component({
  selector: 'app-map',
  template: `<div #host class="app-map rounded border" [style.height]="height()"></div>`,
})
export class MapComponent implements AfterViewInit, OnDestroy {
  readonly markers = input<MapMarker[]>([]);
  readonly polylines = input<MapPolyline[]>([]);
  readonly center = input<[number, number]>(DEFAULT_CENTER);
  readonly zoom = input(7);
  readonly height = input('420px');
  /** Zoom to show all markers and lines whenever they change. */
  readonly fitToData = input(true);
  /** Show a crosshair cursor; clicks emit mapClick. */
  readonly pickable = input(false);

  readonly mapClick = output<LatLng>();
  readonly markerClick = output<number | string>();

  private readonly host = viewChild.required<ElementRef<HTMLDivElement>>('host');
  private map?: L.Map;
  private readonly layer = L.featureGroup();
  private resizeObserver?: ResizeObserver;

  constructor() {
    effect(() => {
      const markers = this.markers();
      const lines = this.polylines();
      if (this.map) {
        this.draw(markers, lines);
      }
    });
  }

  ngAfterViewInit(): void {
    const el = this.host().nativeElement;
    this.map = L.map(el, { center: this.center(), zoom: this.zoom() });
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap contributors',
    }).addTo(this.map);
    this.layer.addTo(this.map);
    if (this.pickable()) {
      el.style.cursor = 'crosshair';
    }
    this.map.on('click', (e: L.LeafletMouseEvent) => this.mapClick.emit({ lat: e.latlng.lat, lng: e.latlng.lng }));
    this.draw(this.markers(), this.polylines());
    // The map is often created inside tabs or modals that resize after first paint.
    this.resizeObserver = new ResizeObserver(() => this.map?.invalidateSize());
    this.resizeObserver.observe(el);
  }

  ngOnDestroy(): void {
    this.resizeObserver?.disconnect();
    this.map?.remove();
  }

  /** Pans to a point (e.g. when a row is selected in a list next to the map). */
  focus(lat: number, lng: number, zoom = 15): void {
    this.map?.setView([lat, lng], zoom);
  }

  private draw(markers: MapMarker[], lines: MapPolyline[]): void {
    this.layer.clearLayers();
    for (const line of lines) {
      if (line.points.length > 1) {
        L.polyline(line.points, { color: line.color ?? '#0d6efd', weight: line.weight ?? 4 }).addTo(this.layer);
      }
    }
    for (const m of markers) {
      if (!Number.isFinite(m.lat) || !Number.isFinite(m.lng)) {
        continue;
      }
      const marker: L.Marker | L.CircleMarker = m.color
        ? L.circleMarker([m.lat, m.lng], { radius: 8, color: '#fff', weight: 2, fillColor: m.color, fillOpacity: 0.95 })
        : L.marker([m.lat, m.lng]);
      if (m.label) {
        marker.bindTooltip(m.label);
      }
      if (m.popup) {
        marker.bindPopup(m.popup);
      }
      if (m.id !== undefined) {
        const id = m.id;
        marker.on('click', () => this.markerClick.emit(id));
      }
      marker.addTo(this.layer);
    }
    if (this.fitToData() && this.map) {
      const bounds = this.layer.getBounds();
      if (bounds.isValid()) {
        this.map.fitBounds(bounds, { padding: [30, 30], maxZoom: 15 });
      }
    }
  }
}
