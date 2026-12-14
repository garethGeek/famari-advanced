package com.famari.common.constants;

/**
 * Role names (same as the PHP system, config/acl.php).
 */
public final class RoleName {

    private RoleName() {
    }

    public static final String SUPER_ADMIN = "super_admin";
    public static final String ADMIN = "admin";
    public static final String MANAGER = "manager";
    public static final String FINANCE_OFFICER = "finance_officer";
    public static final String HR_OFFICER = "hr_officer";
    public static final String OPERATIONS_USER = "operations_user";
    public static final String AUDITOR = "auditor";

    /** Role given to self-registered users (acl.php default_role). */
    public static final String DEFAULT_ROLE = OPERATIONS_USER;
}
