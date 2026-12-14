import { Routes } from '@angular/router';

export const FUEL_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'records' },
  { path: 'records', title: 'Fuel Records', loadComponent: () => import('./records/fuel-record-list.component').then((m) => m.FuelRecordListComponent) },
  { path: 'records/new', title: 'Add Fuel Record', loadComponent: () => import('./records/fuel-record-form.component').then((m) => m.FuelRecordFormComponent) },
  { path: 'stations', title: 'Fuel Stations', loadComponent: () => import('./stations/fuel-station-list.component').then((m) => m.FuelStationListComponent) },
  { path: 'stations/new', title: 'Add Fuel Station', loadComponent: () => import('./stations/fuel-station-form.component').then((m) => m.FuelStationFormComponent) },
];
