package com.famari.uaa.constants;

import com.famari.common.constants.PermissionCode;
import com.famari.common.constants.RoleName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Roles, permissions and the role -> permission assignment, copied from the PHP
 * RolePermissionSeeder and config/acl.php. Used by UaaDataSeeder.
 */
public final class PermissionCatalog {

    private PermissionCatalog() {
    }

    public record RoleDefinition(String name, String displayName, String description, int level) {
    }

    /** Module -> actions (order kept for display). */
    public static final Map<String, List<String>> MODULE_ACTIONS;

    static {
        Map<String, List<String>> m = new LinkedHashMap<>();
        m.put("dashboard", List.of("view"));
        m.put("fleet", List.of("view", "create", "edit", "delete", "approve"));
        m.put("trips", List.of("view", "create", "edit", "delete", "approve"));
        m.put("workshop", List.of("view", "create", "edit", "delete", "approve"));
        m.put("fuel", List.of("view", "create", "edit", "delete", "approve"));
        m.put("tracking", List.of("view", "view_real_time", "manage_devices"));
        m.put("hr", List.of("view", "create", "edit", "delete", "approve"));
        m.put("customers", List.of("view", "create", "edit", "delete"));
        m.put("inventory", List.of("view", "create", "edit", "delete", "adjust"));
        m.put("finance", List.of("view", "create", "edit", "delete", "approve", "reconcile"));
        m.put("accounting", List.of("view", "create", "edit", "delete", "post_journal", "close_period"));
        m.put("reports", List.of("view", "export", "schedule"));
        m.put("settings", List.of("view", "edit", "backup_restore"));
        m.put("admin_users", List.of("view", "create", "edit", "delete", "manage_roles"));
        m.put("admin_logs", List.of("view", "export"));
        MODULE_ACTIONS = Collections.unmodifiableMap(m);
    }

    public static final List<RoleDefinition> ROLES = List.of(
            new RoleDefinition(RoleName.SUPER_ADMIN, "Super Administrator", "Full system access with all permissions.", 100),
            new RoleDefinition(RoleName.ADMIN, "Administrator", "System administration and user management.", 90),
            new RoleDefinition(RoleName.MANAGER, "Manager", "Department/team management and approvals.", 70),
            new RoleDefinition(RoleName.FINANCE_OFFICER, "Finance Officer", "Financial data management and approvals.", 65),
            new RoleDefinition(RoleName.HR_OFFICER, "HR Officer", "Human resources management.", 60),
            new RoleDefinition(RoleName.OPERATIONS_USER, "Operations User", "Daily operational tasks.", 40),
            new RoleDefinition(RoleName.AUDITOR, "Read-Only Auditor", "View-only access for auditing purposes.", 20)
    );

    /** Every permission name, e.g. "fleet.create". */
    public static List<String> allPermissions() {
        List<String> all = new ArrayList<>();
        MODULE_ACTIONS.forEach((module, actions) -> actions.forEach(a -> all.add(module + "." + a)));
        return all;
    }

    /** Permissions given to a role when the role is first created. */
    public static Set<String> permissionsFor(String role) {
        Set<String> set = new LinkedHashSet<>();
        switch (role) {
            case RoleName.SUPER_ADMIN -> set.addAll(allPermissions());
            case RoleName.ADMIN -> {
                set.addAll(allPermissions());
                set.remove(PermissionCode.SETTINGS_BACKUP_RESTORE);
                set.remove(PermissionCode.ADMIN_LOGS_EXPORT);
            }
            case RoleName.MANAGER -> set.addAll(List.of(
                    PermissionCode.DASHBOARD_VIEW,
                    PermissionCode.FLEET_VIEW, PermissionCode.FLEET_CREATE, PermissionCode.FLEET_EDIT, PermissionCode.FLEET_DELETE, PermissionCode.FLEET_APPROVE,
                    PermissionCode.TRIPS_VIEW, PermissionCode.TRIPS_CREATE, PermissionCode.TRIPS_EDIT, PermissionCode.TRIPS_DELETE, PermissionCode.TRIPS_APPROVE,
                    PermissionCode.WORKSHOP_VIEW, PermissionCode.WORKSHOP_CREATE, PermissionCode.WORKSHOP_EDIT, PermissionCode.WORKSHOP_DELETE, PermissionCode.WORKSHOP_APPROVE,
                    PermissionCode.FUEL_VIEW, PermissionCode.FUEL_CREATE, PermissionCode.FUEL_EDIT,
                    PermissionCode.TRACKING_VIEW, PermissionCode.TRACKING_VIEW_REAL_TIME,
                    PermissionCode.HR_VIEW, PermissionCode.HR_CREATE, PermissionCode.HR_EDIT,
                    PermissionCode.CUSTOMERS_VIEW, PermissionCode.CUSTOMERS_CREATE, PermissionCode.CUSTOMERS_EDIT,
                    PermissionCode.INVENTORY_VIEW,
                    PermissionCode.FINANCE_VIEW,
                    PermissionCode.ACCOUNTING_VIEW,
                    PermissionCode.REPORTS_VIEW, PermissionCode.REPORTS_EXPORT));
            case RoleName.FINANCE_OFFICER -> set.addAll(List.of(
                    PermissionCode.DASHBOARD_VIEW,
                    PermissionCode.FINANCE_VIEW, PermissionCode.FINANCE_CREATE, PermissionCode.FINANCE_EDIT, PermissionCode.FINANCE_DELETE,
                    PermissionCode.FINANCE_APPROVE, PermissionCode.FINANCE_RECONCILE,
                    PermissionCode.ACCOUNTING_VIEW, PermissionCode.ACCOUNTING_CREATE, PermissionCode.ACCOUNTING_EDIT, PermissionCode.ACCOUNTING_POST_JOURNAL,
                    PermissionCode.REPORTS_VIEW, PermissionCode.REPORTS_EXPORT));
            case RoleName.HR_OFFICER -> set.addAll(List.of(
                    PermissionCode.DASHBOARD_VIEW,
                    PermissionCode.HR_VIEW, PermissionCode.HR_CREATE, PermissionCode.HR_EDIT, PermissionCode.HR_DELETE,
                    PermissionCode.REPORTS_VIEW, PermissionCode.REPORTS_EXPORT));
            case RoleName.OPERATIONS_USER -> set.addAll(List.of(
                    PermissionCode.DASHBOARD_VIEW,
                    PermissionCode.FLEET_VIEW, PermissionCode.FLEET_CREATE, PermissionCode.FLEET_EDIT,
                    PermissionCode.TRIPS_VIEW, PermissionCode.TRIPS_CREATE, PermissionCode.TRIPS_EDIT,
                    PermissionCode.WORKSHOP_VIEW, PermissionCode.WORKSHOP_CREATE, PermissionCode.WORKSHOP_EDIT,
                    PermissionCode.FUEL_VIEW, PermissionCode.FUEL_CREATE, PermissionCode.FUEL_EDIT,
                    PermissionCode.TRACKING_VIEW, PermissionCode.TRACKING_VIEW_REAL_TIME,
                    PermissionCode.CUSTOMERS_VIEW, PermissionCode.CUSTOMERS_CREATE, PermissionCode.CUSTOMERS_EDIT,
                    PermissionCode.INVENTORY_VIEW, PermissionCode.INVENTORY_ADJUST,
                    PermissionCode.REPORTS_VIEW));
            case RoleName.AUDITOR -> set.addAll(List.of(
                    PermissionCode.DASHBOARD_VIEW,
                    PermissionCode.FLEET_VIEW, PermissionCode.TRIPS_VIEW, PermissionCode.WORKSHOP_VIEW, PermissionCode.FUEL_VIEW,
                    PermissionCode.TRACKING_VIEW, PermissionCode.HR_VIEW, PermissionCode.CUSTOMERS_VIEW, PermissionCode.INVENTORY_VIEW,
                    PermissionCode.FINANCE_VIEW, PermissionCode.ACCOUNTING_VIEW,
                    PermissionCode.REPORTS_VIEW, PermissionCode.REPORTS_EXPORT,
                    PermissionCode.ADMIN_LOGS_VIEW));
            default -> {
                // unknown role: no permissions
            }
        }
        return set;
    }

    /** "admin_users" + "manage_roles" -> "Admin Users - Manage Roles". */
    public static String displayName(String module, String action) {
        return title(module) + " - " + title(action);
    }

    private static String title(String value) {
        StringBuilder sb = new StringBuilder();
        for (String part : value.split("_")) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }
}
