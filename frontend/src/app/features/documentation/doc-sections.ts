import { Type } from '@angular/core';

export type DocGroup = 'core' | 'business' | 'system';

export interface DocSection {
  /** URL segment: /documentation/:key */
  key: string;
  title: string;
  icon: string;
  group: DocGroup;
  load: () => Promise<Type<unknown>>;
}

/** Same sections, titles and order as the PHP DocumentationController::section() list. */
export const DOC_SECTIONS: DocSection[] = [
  { key: 'overview', title: 'System Overview', icon: 'house', group: 'core', load: () => import('./sections/overview-doc.component').then((m) => m.OverviewDocComponent) },
  { key: 'fleet', title: 'Fleet Management', icon: 'truck', group: 'core', load: () => import('./sections/fleet-doc.component').then((m) => m.FleetDocComponent) },
  { key: 'trips', title: 'Trip Management', icon: 'signpost-split', group: 'core', load: () => import('./sections/trips-doc.component').then((m) => m.TripsDocComponent) },
  { key: 'workshop', title: 'Workshop & Maintenance', icon: 'wrench-adjustable', group: 'core', load: () => import('./sections/workshop-doc.component').then((m) => m.WorkshopDocComponent) },
  { key: 'fuel', title: 'Fuel Management', icon: 'fuel-pump', group: 'core', load: () => import('./sections/fuel-doc.component').then((m) => m.FuelDocComponent) },
  { key: 'hr', title: 'Human Resources', icon: 'people', group: 'business', load: () => import('./sections/hr-doc.component').then((m) => m.HrDocComponent) },
  { key: 'customers', title: 'Customer Management', icon: 'person-lines-fill', group: 'business', load: () => import('./sections/customers-doc.component').then((m) => m.CustomersDocComponent) },
  { key: 'inventory', title: 'Inventory Management', icon: 'boxes', group: 'business', load: () => import('./sections/inventory-doc.component').then((m) => m.InventoryDocComponent) },
  { key: 'finance', title: 'Finance & Accounting', icon: 'currency-dollar', group: 'business', load: () => import('./sections/finance-doc.component').then((m) => m.FinanceDocComponent) },
  { key: 'reports', title: 'Reports & Analytics', icon: 'bar-chart', group: 'business', load: () => import('./sections/reports-doc.component').then((m) => m.ReportsDocComponent) },
  { key: 'settings', title: 'System Settings', icon: 'gear', group: 'system', load: () => import('./sections/settings-doc.component').then((m) => m.SettingsDocComponent) },
  { key: 'sms', title: 'SMS Integration', icon: 'chat-dots', group: 'system', load: () => import('./sections/sms-doc.component').then((m) => m.SmsDocComponent) },
  { key: 'api', title: 'API Documentation', icon: 'code-slash', group: 'system', load: () => import('./sections/api-doc.component').then((m) => m.ApiDocComponent) },
  { key: 'troubleshooting', title: 'Troubleshooting', icon: 'question-circle', group: 'system', load: () => import('./sections/troubleshooting-doc.component').then((m) => m.TroubleshootingDocComponent) },
];

export const DOC_GROUPS: { key: DocGroup; title: string; icon: string; color: string }[] = [
  { key: 'core', title: 'Core Operations', icon: 'truck', color: 'primary' },
  { key: 'business', title: 'Business Management', icon: 'briefcase', color: 'success' },
  { key: 'system', title: 'System & Technical', icon: 'gear', color: 'warning' },
];

export function findDocSection(key: string | null | undefined): DocSection | undefined {
  return DOC_SECTIONS.find((s) => s.key === key);
}
