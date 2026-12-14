import { Routes } from '@angular/router';

export const FLEET_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'vehicles' },
  { path: 'vehicles', title: 'Vehicles', loadComponent: () => import('./vehicles/vehicle-list.component').then((m) => m.VehicleListComponent) },
  { path: 'vehicles/new', title: 'Add Vehicle', loadComponent: () => import('./vehicles/vehicle-form.component').then((m) => m.VehicleFormComponent) },
  { path: 'vehicles/:id', title: 'Vehicle Details', loadComponent: () => import('./vehicles/vehicle-detail.component').then((m) => m.VehicleDetailComponent) },
  { path: 'vehicles/:id/edit', title: 'Edit Vehicle', loadComponent: () => import('./vehicles/vehicle-form.component').then((m) => m.VehicleFormComponent) },
  { path: 'drivers', title: 'Drivers', loadComponent: () => import('./drivers/driver-list.component').then((m) => m.DriverListComponent) },
  { path: 'drivers/new', title: 'Add Driver', loadComponent: () => import('./drivers/driver-form.component').then((m) => m.DriverFormComponent) },
  { path: 'drivers/:id', title: 'Driver Details', loadComponent: () => import('./drivers/driver-detail.component').then((m) => m.DriverDetailComponent) },
  { path: 'drivers/:id/edit', title: 'Edit Driver', loadComponent: () => import('./drivers/driver-form.component').then((m) => m.DriverFormComponent) },
];
