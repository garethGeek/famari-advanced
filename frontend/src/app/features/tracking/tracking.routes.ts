import { Routes } from '@angular/router';

export const TRACKING_ROUTES: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'GPS Tracking',
    loadComponent: () => import('./dashboard/tracking-dashboard.component').then((m) => m.TrackingDashboardComponent),
  },
  {
    path: 'live',
    title: 'Live Tracking',
    loadComponent: () => import('./live/live-tracking.component').then((m) => m.LiveTrackingComponent),
  },
  {
    path: 'devices',
    title: 'Tracking Devices',
    loadComponent: () => import('./devices/device-list.component').then((m) => m.DeviceListComponent),
  },
  {
    path: 'fuel-sensors',
    title: 'Fuel Sensors',
    loadComponent: () => import('./fuel-sensors/fuel-sensor-list.component').then((m) => m.FuelSensorListComponent),
  },
  {
    path: 'trips',
    title: 'Tracked Trips',
    loadComponent: () => import('./trips/trip-list.component').then((m) => m.TripListComponent),
  },
  {
    path: 'trips/:id',
    title: 'Trip Details',
    loadComponent: () => import('./trips/trip-detail.component').then((m) => m.TripDetailComponent),
  },
  {
    path: 'reports',
    title: 'Tracking Reports',
    loadComponent: () => import('./reports/tracking-reports.component').then((m) => m.TrackingReportsComponent),
  },
];
