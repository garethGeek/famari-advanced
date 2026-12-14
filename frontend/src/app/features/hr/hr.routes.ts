import { Routes } from '@angular/router';

export const HR_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'employees' },

  { path: 'employees', title: 'Employees', loadComponent: () => import('./employees/employee-list.component').then((m) => m.EmployeeListComponent) },
  { path: 'employees/new', title: 'Add Employee', loadComponent: () => import('./employees/employee-form.component').then((m) => m.EmployeeFormComponent) },
  { path: 'employees/:id', title: 'Employee Details', loadComponent: () => import('./employees/employee-detail.component').then((m) => m.EmployeeDetailComponent) },
  { path: 'employees/:id/edit', title: 'Edit Employee', loadComponent: () => import('./employees/employee-form.component').then((m) => m.EmployeeFormComponent) },

  { path: 'attendance', title: 'Attendance', loadComponent: () => import('./attendance/attendance-list.component').then((m) => m.AttendanceListComponent) },
  { path: 'attendance/new', title: 'Add Manual Attendance', loadComponent: () => import('./attendance/attendance-form.component').then((m) => m.AttendanceFormComponent) },
  { path: 'attendance/:id/edit', title: 'Edit Attendance', loadComponent: () => import('./attendance/attendance-form.component').then((m) => m.AttendanceFormComponent) },

  { path: 'payroll', title: 'Payroll', loadComponent: () => import('./payroll/payroll-list.component').then((m) => m.PayrollListComponent) },
  { path: 'payroll/new', title: 'Create Payroll', loadComponent: () => import('./payroll/payroll-form.component').then((m) => m.PayrollFormComponent) },

  { path: 'zkteco', title: 'ZKTeco Devices', loadComponent: () => import('./zkteco/device-list.component').then((m) => m.DeviceListComponent) },
  { path: 'zkteco/new', title: 'Add ZKTeco Device', loadComponent: () => import('./zkteco/device-form.component').then((m) => m.DeviceFormComponent) },
  { path: 'zkteco/:id', title: 'ZKTeco Device', loadComponent: () => import('./zkteco/device-detail.component').then((m) => m.DeviceDetailComponent) },
  { path: 'zkteco/:id/edit', title: 'Edit ZKTeco Device', loadComponent: () => import('./zkteco/device-form.component').then((m) => m.DeviceFormComponent) },
  { path: 'zkteco/:id/attendance', title: 'Device Attendance', loadComponent: () => import('./zkteco/device-attendance.component').then((m) => m.DeviceAttendanceComponent) },
];
