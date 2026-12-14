package com.famari.common.constants;

/**
 * Every permission of the system ("module.action"), the same 63 permissions as the PHP
 * RolePermissionSeeder. They are seeded, assigned to roles and loaded into the security
 * context, and each endpoint names the one it needs with {@code @RequiredPermission},
 * but they are NOT enforced yet.
 */
public final class PermissionCode {

    private PermissionCode() {
    }

    // Dashboard
    public static final String DASHBOARD_VIEW = "dashboard.view";

    // Fleet (vehicles, drivers)
    public static final String FLEET_VIEW = "fleet.view";
    public static final String FLEET_CREATE = "fleet.create";
    public static final String FLEET_EDIT = "fleet.edit";
    public static final String FLEET_DELETE = "fleet.delete";
    public static final String FLEET_APPROVE = "fleet.approve";

    // Trips
    public static final String TRIPS_VIEW = "trips.view";
    public static final String TRIPS_CREATE = "trips.create";
    public static final String TRIPS_EDIT = "trips.edit";
    public static final String TRIPS_DELETE = "trips.delete";
    public static final String TRIPS_APPROVE = "trips.approve";

    // Workshop (maintenance, schedules, requests, spare parts, purchase orders, job cards, requisitions)
    public static final String WORKSHOP_VIEW = "workshop.view";
    public static final String WORKSHOP_CREATE = "workshop.create";
    public static final String WORKSHOP_EDIT = "workshop.edit";
    public static final String WORKSHOP_DELETE = "workshop.delete";
    public static final String WORKSHOP_APPROVE = "workshop.approve";

    // Fuel
    public static final String FUEL_VIEW = "fuel.view";
    public static final String FUEL_CREATE = "fuel.create";
    public static final String FUEL_EDIT = "fuel.edit";
    public static final String FUEL_DELETE = "fuel.delete";
    public static final String FUEL_APPROVE = "fuel.approve";

    // GPS tracking
    public static final String TRACKING_VIEW = "tracking.view";
    public static final String TRACKING_VIEW_REAL_TIME = "tracking.view_real_time";
    public static final String TRACKING_MANAGE_DEVICES = "tracking.manage_devices";

    // HR (employees, attendance, payroll, ZKTeco)
    public static final String HR_VIEW = "hr.view";
    public static final String HR_CREATE = "hr.create";
    public static final String HR_EDIT = "hr.edit";
    public static final String HR_DELETE = "hr.delete";
    public static final String HR_APPROVE = "hr.approve";

    // Customers and orders
    public static final String CUSTOMERS_VIEW = "customers.view";
    public static final String CUSTOMERS_CREATE = "customers.create";
    public static final String CUSTOMERS_EDIT = "customers.edit";
    public static final String CUSTOMERS_DELETE = "customers.delete";

    // Inventory
    public static final String INVENTORY_VIEW = "inventory.view";
    public static final String INVENTORY_CREATE = "inventory.create";
    public static final String INVENTORY_EDIT = "inventory.edit";
    public static final String INVENTORY_DELETE = "inventory.delete";
    public static final String INVENTORY_ADJUST = "inventory.adjust";

    // Finance (expenses, revenue, income, invoices, cash receipts)
    public static final String FINANCE_VIEW = "finance.view";
    public static final String FINANCE_CREATE = "finance.create";
    public static final String FINANCE_EDIT = "finance.edit";
    public static final String FINANCE_DELETE = "finance.delete";
    public static final String FINANCE_APPROVE = "finance.approve";
    public static final String FINANCE_RECONCILE = "finance.reconcile";

    // Accounting
    public static final String ACCOUNTING_VIEW = "accounting.view";
    public static final String ACCOUNTING_CREATE = "accounting.create";
    public static final String ACCOUNTING_EDIT = "accounting.edit";
    public static final String ACCOUNTING_DELETE = "accounting.delete";
    public static final String ACCOUNTING_POST_JOURNAL = "accounting.post_journal";
    public static final String ACCOUNTING_CLOSE_PERIOD = "accounting.close_period";

    // Reports
    public static final String REPORTS_VIEW = "reports.view";
    public static final String REPORTS_EXPORT = "reports.export";
    public static final String REPORTS_SCHEDULE = "reports.schedule";

    // Settings (general, SMS, ZKTeco devices, integrations)
    public static final String SETTINGS_VIEW = "settings.view";
    public static final String SETTINGS_EDIT = "settings.edit";
    public static final String SETTINGS_BACKUP_RESTORE = "settings.backup_restore";

    // User administration
    public static final String ADMIN_USERS_VIEW = "admin_users.view";
    public static final String ADMIN_USERS_CREATE = "admin_users.create";
    public static final String ADMIN_USERS_EDIT = "admin_users.edit";
    public static final String ADMIN_USERS_DELETE = "admin_users.delete";
    public static final String ADMIN_USERS_MANAGE_ROLES = "admin_users.manage_roles";

    // Audit logs
    public static final String ADMIN_LOGS_VIEW = "admin_logs.view";
    public static final String ADMIN_LOGS_EXPORT = "admin_logs.export";
}
