import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'users' },
  { path: 'users', title: 'Users', loadComponent: () => import('./users/user-list.component').then((m) => m.UserListComponent) },
  { path: 'roles', title: 'Roles & Permissions', loadComponent: () => import('./roles/role-list.component').then((m) => m.RoleListComponent) },
  { path: 'audit-logs', title: 'Audit Logs', loadComponent: () => import('./audit-logs/audit-log-list.component').then((m) => m.AuditLogListComponent) },
];
