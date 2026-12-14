import { Routes } from '@angular/router';

/** Settings screens (PHP resources/views/settings/{index,general,integrations,sms,users}). ZKTeco devices live in HR. */
export const SETTINGS_ROUTES: Routes = [
  { path: '', pathMatch: 'full', title: 'Settings', loadComponent: () => import('./settings-home/settings-home.component').then((m) => m.SettingsHomeComponent) },
  { path: 'general', title: 'General Settings', loadComponent: () => import('./general/general-settings.component').then((m) => m.GeneralSettingsComponent) },
  { path: 'integrations', title: 'Integrations', loadComponent: () => import('./integrations/integrations.component').then((m) => m.IntegrationsComponent) },
  { path: 'sms', title: 'SMS Settings', loadComponent: () => import('./sms/sms-settings.component').then((m) => m.SmsSettingsComponent) },
  { path: 'users', title: 'User Settings', loadComponent: () => import('./users/user-settings.component').then((m) => m.UserSettingsComponent) },
];
