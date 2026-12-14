import { Routes } from '@angular/router';

const recordList = () =>
  import('./maintenance-records/maintenance-record-list.component').then((m) => m.MaintenanceRecordListComponent);
const recordForm = () =>
  import('./maintenance-records/maintenance-record-form.component').then((m) => m.MaintenanceRecordFormComponent);
const recordDetail = () =>
  import('./maintenance-records/maintenance-record-detail.component').then((m) => m.MaintenanceRecordDetailComponent);
const scheduleList = () => import('./schedules/schedule-list.component').then((m) => m.ScheduleListComponent);
const scheduleForm = () => import('./schedules/schedule-form.component').then((m) => m.ScheduleFormComponent);
const requestList = () =>
  import('./maintenance-requests/maintenance-request-list.component').then((m) => m.MaintenanceRequestListComponent);
const requestForm = () =>
  import('./maintenance-requests/maintenance-request-form.component').then((m) => m.MaintenanceRequestFormComponent);
const requestDetail = () =>
  import('./maintenance-requests/maintenance-request-detail.component').then((m) => m.MaintenanceRequestDetailComponent);
const sparePartList = () => import('./spare-parts/spare-part-list.component').then((m) => m.SparePartListComponent);
const sparePartForm = () => import('./spare-parts/spare-part-form.component').then((m) => m.SparePartFormComponent);
const purchaseOrderList = () =>
  import('./purchase-orders/purchase-order-list.component').then((m) => m.PurchaseOrderListComponent);
const purchaseOrderDetail = () =>
  import('./purchase-orders/purchase-order-detail.component').then((m) => m.PurchaseOrderDetailComponent);

/**
 * Workshop home, maintenance records, schedules, maintenance requests, spare parts and purchase orders.
 * PHP had no workshop dashboard ("Workshop Home" opened the maintenance records), so '' redirects there.
 * Literal paths come before ":id" so "new" is not taken as an id.
 */
export const WORKSHOP_MAINTENANCE_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'maintenance' },

  { path: 'maintenance', title: 'Maintenance Records', loadComponent: recordList },
  { path: 'maintenance/new', title: 'Add Maintenance Record', loadComponent: recordForm },
  { path: 'maintenance/:id/edit', title: 'Edit Maintenance Record', loadComponent: recordForm },
  { path: 'maintenance/:id', title: 'Maintenance Record', loadComponent: recordDetail },

  { path: 'schedules', title: 'Maintenance Schedules', loadComponent: scheduleList },
  { path: 'schedules/new', title: 'Schedule Maintenance', loadComponent: scheduleForm },
  { path: 'schedules/:id/edit', title: 'Edit Maintenance Schedule', loadComponent: scheduleForm },

  { path: 'requests', title: 'Maintenance Requests', loadComponent: requestList },
  { path: 'requests/new', title: 'New Maintenance Request', loadComponent: requestForm },
  { path: 'requests/:id', title: 'Maintenance Request', loadComponent: requestDetail },

  { path: 'spare-parts', title: 'Spare Parts', loadComponent: sparePartList },
  { path: 'spare-parts/new', title: 'Add Spare Part', loadComponent: sparePartForm },
  { path: 'spare-parts/:id/edit', title: 'Edit Spare Part', loadComponent: sparePartForm },

  { path: 'purchase-orders', title: 'Purchase Orders', loadComponent: purchaseOrderList },
  { path: 'purchase-orders/:id', title: 'Purchase Order', loadComponent: purchaseOrderDetail },
];
