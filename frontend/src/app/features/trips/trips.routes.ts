import { Routes } from '@angular/router';

export const TRIP_ROUTES: Routes = [
  { path: '', title: 'Trips', loadComponent: () => import('./trip-list/trip-list.component').then((m) => m.TripListComponent) },
  { path: 'new', title: 'Create Trip', loadComponent: () => import('./trip-create/trip-create.component').then((m) => m.TripCreateComponent) },
  { path: ':id', title: 'Trip Details', loadComponent: () => import('./trip-detail/trip-detail.component').then((m) => m.TripDetailComponent) },
  { path: ':id/edit', title: 'Edit Trip', loadComponent: () => import('./trip-edit/trip-edit.component').then((m) => m.TripEditComponent) },
];
