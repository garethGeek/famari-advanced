/**
 * Sidebar menu, same groups and order as the PHP layout (resources/views/layouts/main.blade.php).
 * permission: the code that will hide the item once permissions are enforced (identified only for now).
 * roles: shown only to these roles (used for Admin, as in the PHP app).
 */
export interface MenuItem {
  label: string;
  icon?: string;
  link?: string;
  /** Extra query params for the link. */
  queryParams?: Record<string, string | number>;
  /** Match the link exactly when marking it active. */
  exact?: boolean;
  permission?: string;
  roles?: string[];
  children?: MenuItem[];
}

export const MENU: MenuItem[] = [
  { label: 'Dashboard', icon: 'grid-1x2', link: '/dashboard', permission: 'dashboard.view' },
  {
    label: 'Fleet & Trips',
    icon: 'truck',
    children: [
      { label: 'Vehicles', icon: 'car-front', link: '/fleet/vehicles', permission: 'fleet.view' },
      { label: 'Drivers', icon: 'person-badge', link: '/fleet/drivers', permission: 'fleet.view' },
      { label: 'All Trips', icon: 'signpost-split', link: '/trips', exact: true, permission: 'trips.view' },
      { label: 'Create Trip', icon: 'plus-lg', link: '/trips/new', permission: 'trips.create' },
    ],
  },
  {
    label: 'Workshop',
    icon: 'wrench-adjustable',
    children: [
      { label: 'Workshop Home', icon: 'house', link: '/workshop', exact: true, permission: 'workshop.view' },
      { label: 'Job Cards', icon: 'clipboard-check', link: '/workshop/job-cards', exact: true, permission: 'workshop.view' },
      { label: 'New Job Card', icon: 'plus-lg', link: '/workshop/job-cards/new', permission: 'workshop.create' },
      { label: 'Maintenance Records', icon: 'file-medical', link: '/workshop/maintenance', permission: 'workshop.view' },
      { label: 'Maintenance Schedules', icon: 'calendar-event', link: '/workshop/schedules', permission: 'workshop.view' },
      { label: 'Maintenance Requests', icon: 'tools', link: '/workshop/requests', permission: 'workshop.view' },
      { label: 'Spare Parts', icon: 'gear', link: '/workshop/spare-parts', permission: 'workshop.view' },
      { label: 'Purchase Orders', icon: 'cart', link: '/workshop/purchase-orders', permission: 'workshop.view' },
      { label: 'Requisitions', icon: 'list-check', link: '/workshop/requisitions', exact: true, permission: 'workshop.view' },
      { label: 'New Requisition', icon: 'plus-circle', link: '/workshop/requisitions/new', permission: 'workshop.create' },
      { label: 'Manager Queue', icon: 'inbox', link: '/workshop/requisitions/manager-queue', permission: 'workshop.approve' },
      { label: 'Head Queue', icon: 'check2-square', link: '/workshop/requisitions/head-queue', permission: 'workshop.approve' },
    ],
  },
  {
    label: 'Fuel',
    icon: 'fuel-pump',
    children: [
      { label: 'Fuel Records', icon: 'receipt', link: '/fuel/records', permission: 'fuel.view' },
      { label: 'Fuel Stations', icon: 'geo-alt', link: '/fuel/stations', permission: 'fuel.view' },
    ],
  },
  {
    label: 'GPS Tracking',
    icon: 'geo',
    children: [
      { label: 'Dashboard', icon: 'speedometer2', link: '/tracking', exact: true, permission: 'tracking.view' },
      { label: 'Live Tracking', icon: 'broadcast', link: '/tracking/live', permission: 'tracking.view' },
      { label: 'Devices', icon: 'router', link: '/tracking/devices', permission: 'tracking.view' },
      { label: 'Fuel Sensors', icon: 'droplet-half', link: '/tracking/fuel-sensors', permission: 'tracking.view' },
      { label: 'Trips', icon: 'sign-turn-right', link: '/tracking/trips', permission: 'tracking.view' },
      { label: 'Reports', icon: 'file-earmark-bar-graph', link: '/tracking/reports', permission: 'tracking.view' },
    ],
  },
  {
    label: 'HR',
    icon: 'people',
    children: [
      { label: 'Employees', icon: 'person-vcard', link: '/hr/employees', permission: 'hr.view' },
      { label: 'Payroll', icon: 'cash-stack', link: '/hr/payroll', permission: 'hr.view' },
      { label: 'Attendance', icon: 'calendar-check', link: '/hr/attendance', permission: 'hr.view' },
      { label: 'ZKTeco Devices', icon: 'fingerprint', link: '/hr/zkteco', permission: 'hr.view' },
    ],
  },
  {
    label: 'Customers',
    icon: 'person-lines-fill',
    children: [
      { label: 'Customers', icon: 'people', link: '/customers', exact: true, permission: 'customers.view' },
      { label: 'Orders', icon: 'bag', link: '/customers/orders', permission: 'customers.view' },
    ],
  },
  {
    label: 'Inventory',
    icon: 'boxes',
    children: [
      { label: 'Items', icon: 'box-seam', link: '/inventory/items', permission: 'inventory.view' },
      { label: 'Suppliers', icon: 'building', link: '/inventory/suppliers', permission: 'inventory.view' },
      { label: 'Stock Movements', icon: 'arrow-left-right', link: '/inventory/movements', permission: 'inventory.view' },
    ],
  },
  {
    label: 'Finance',
    icon: 'currency-dollar',
    children: [
      { label: 'Income', icon: 'graph-up-arrow', link: '/finance/income', permission: 'finance.view' },
      { label: 'Expenses', icon: 'graph-down-arrow', link: '/finance/expenses', permission: 'finance.view' },
      { label: 'Revenue', icon: 'bar-chart-line', link: '/finance/revenue', permission: 'finance.view' },
      { label: 'Invoices', icon: 'file-earmark-text', link: '/finance/invoices', permission: 'finance.view' },
      { label: 'Cash Receipts', icon: 'receipt-cutoff', link: '/finance/cash-receipts', permission: 'finance.view' },
    ],
  },
  {
    label: 'Accounting',
    icon: 'calculator',
    children: [
      { label: 'Dashboard', icon: 'speedometer', link: '/accounting', exact: true, permission: 'accounting.view' },
      { label: 'Chart of Accounts', icon: 'diagram-3', link: '/accounting/chart-of-accounts', permission: 'accounting.view' },
      { label: 'Journal Entries', icon: 'journal-text', link: '/accounting/journal-entries', permission: 'accounting.view' },
      { label: 'Accounts Receivable', icon: 'box-arrow-in-down', link: '/accounting/receivables', permission: 'accounting.view' },
      { label: 'Accounts Payable', icon: 'box-arrow-up', link: '/accounting/payables', permission: 'accounting.view' },
      { label: 'Bank & Cash', icon: 'bank', link: '/accounting/bank-cash', permission: 'accounting.view' },
      { label: 'Fixed Assets', icon: 'building-gear', link: '/accounting/fixed-assets', permission: 'accounting.view' },
      { label: 'Budgeting', icon: 'piggy-bank', link: '/accounting/budgets', permission: 'accounting.view' },
      { label: 'Reports', icon: 'file-earmark-spreadsheet', link: '/accounting/reports', permission: 'accounting.view' },
    ],
  },
  {
    label: 'Reports',
    icon: 'bar-chart',
    children: [
      { label: 'Fleet & Trip Reports', icon: 'truck', link: '/reports/fleet', permission: 'reports.view' },
      { label: 'Financial Reports', icon: 'cash-coin', link: '/reports/financial', permission: 'reports.view' },
      { label: 'Operational Reports', icon: 'clipboard-data', link: '/reports/operational', permission: 'reports.view' },
    ],
  },
  { label: 'Settings', icon: 'gear', link: '/settings', permission: 'settings.view' },
  { label: 'Documentation', icon: 'book', link: '/documentation' },
  {
    label: 'Admin',
    icon: 'shield-lock',
    roles: ['super_admin', 'admin'],
    children: [
      { label: 'User Management', icon: 'people', link: '/admin/users', permission: 'admin_users.view' },
      { label: 'Roles & Permissions', icon: 'key', link: '/admin/roles', permission: 'admin_users.manage_roles' },
      { label: 'Audit Logs', icon: 'clock-history', link: '/admin/audit-logs', permission: 'admin_logs.view' },
    ],
  },
];
