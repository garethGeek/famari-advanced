import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard, signedInGuard } from './core/auth/auth.guards';
import { AuthLayoutComponent } from './layout/auth-layout/auth-layout.component';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';

export const routes: Routes = [
  // Public pages
  {
    path: '',
    component: AuthLayoutComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'login' },
      { path: 'login', title: 'Sign in', canActivate: [guestGuard], loadComponent: () => import('./features/auth/login/login.component').then((m) => m.LoginComponent) },
      { path: 'register', title: 'Register', canActivate: [guestGuard], loadComponent: () => import('./features/auth/register/register.component').then((m) => m.RegisterComponent) },
      { path: 'forgot-password', title: 'Forgot password', canActivate: [guestGuard], loadComponent: () => import('./features/auth/forgot-password/forgot-password.component').then((m) => m.ForgotPasswordComponent) },
      { path: 'reset-password', title: 'Reset password', loadComponent: () => import('./features/auth/reset-password/reset-password.component').then((m) => m.ResetPasswordComponent) },
      { path: 'verify-email', title: 'Verify email', loadComponent: () => import('./features/auth/verify-email/verify-email.component').then((m) => m.VerifyEmailComponent) },
      { path: 'verify-notice', title: 'Verify your email', canActivate: [signedInGuard], loadComponent: () => import('./features/auth/verify-notice/verify-notice.component').then((m) => m.VerifyNoticeComponent) },
    ],
  },
  // Signed-in area
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    canActivateChild: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', loadChildren: () => import('./features/dashboard/dashboard.routes').then((m) => m.DASHBOARD_ROUTES) },
      { path: 'fleet', loadChildren: () => import('./features/fleet/fleet.routes').then((m) => m.FLEET_ROUTES) },
      { path: 'trips', loadChildren: () => import('./features/trips/trips.routes').then((m) => m.TRIP_ROUTES) },
      { path: 'workshop', loadChildren: () => import('./features/workshop/workshop.routes').then((m) => m.WORKSHOP_ROUTES) },
      { path: 'fuel', loadChildren: () => import('./features/fuel/fuel.routes').then((m) => m.FUEL_ROUTES) },
      { path: 'tracking', loadChildren: () => import('./features/tracking/tracking.routes').then((m) => m.TRACKING_ROUTES) },
      { path: 'hr', loadChildren: () => import('./features/hr/hr.routes').then((m) => m.HR_ROUTES) },
      { path: 'customers', loadChildren: () => import('./features/customers/customers.routes').then((m) => m.CUSTOMER_ROUTES) },
      { path: 'inventory', loadChildren: () => import('./features/inventory/inventory.routes').then((m) => m.INVENTORY_ROUTES) },
      { path: 'finance', loadChildren: () => import('./features/finance/finance.routes').then((m) => m.FINANCE_ROUTES) },
      { path: 'accounting', loadChildren: () => import('./features/accounting/accounting.routes').then((m) => m.ACCOUNTING_ROUTES) },
      { path: 'reports', loadChildren: () => import('./features/reports/reports.routes').then((m) => m.REPORT_ROUTES) },
      { path: 'settings', loadChildren: () => import('./features/settings/settings.routes').then((m) => m.SETTINGS_ROUTES) },
      { path: 'documentation', loadChildren: () => import('./features/documentation/documentation.routes').then((m) => m.DOCUMENTATION_ROUTES) },
      { path: 'profile', title: 'Profile', loadComponent: () => import('./features/profile/profile.component').then((m) => m.ProfileComponent) },
      {
        path: 'admin',
        canActivate: [roleGuard],
        data: { roles: ['super_admin', 'admin'] },
        loadChildren: () => import('./features/admin/admin.routes').then((m) => m.ADMIN_ROUTES),
      },
      { path: 'forbidden', title: 'Access denied', data: { code: 403 }, loadComponent: () => import('./features/errors/error-page.component').then((m) => m.ErrorPageComponent) },
      { path: '**', title: 'Not found', data: { code: 404 }, loadComponent: () => import('./features/errors/error-page.component').then((m) => m.ErrorPageComponent) },
    ],
  },
];
