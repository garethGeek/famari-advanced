import { Routes } from '@angular/router';

export const CUSTOMER_ROUTES: Routes = [
  { path: '', title: 'Customers', loadComponent: () => import('./customer-list/customer-list.component').then((m) => m.CustomerListComponent) },
  { path: 'orders', title: 'Customer Orders', loadComponent: () => import('./order-list/order-list.component').then((m) => m.OrderListComponent) },
  { path: ':id', title: 'Customer Details', loadComponent: () => import('./customer-detail/customer-detail.component').then((m) => m.CustomerDetailComponent) },
];
