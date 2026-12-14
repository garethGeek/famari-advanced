# Roles and permissions (identified, not enforced)

The roles, permissions and assignments below are copied from the PHP `RolePermissionSeeder` / `config/acl.php`.
They are seeded at start-up by `uaa-module/seeder/UaaDataSeeder` (source: `uaa-module/constants/PermissionCatalog.java`),
returned by `GET /api/v1/auth/me` and `GET /api/v1/roles`, and put in the JWT as authorities.

**Status: identified only.** Every endpoint carries `@RequiredPermission("...")` naming the permission it will need,
but nothing blocks a request yet. The only access rule in force (as in the PHP app) is that the Admin screens are shown to
`super_admin` and `admin` only (frontend route guard). Next step when you are ready:
1. Backend: enforce `@RequiredPermission` with a small aspect (or replace it with `@PreAuthorize("hasAuthority(fleet.create)")`).
2. Frontend: hide menu items and buttons with `auth.can(fleet.create)` (menu items already carry their permission code in `layout/menu.ts`).

## Roles

| Role | Display name | Level | Description |
|---|---|---|---|
| super_admin | Super Administrator | 100 | Full system access with all permissions. |
| admin | Administrator | 90 | System administration and user management. |
| manager | Manager | 70 | Department/team management and approvals. |
| finance_officer | Finance Officer | 65 | Financial data management and approvals. |
| hr_officer | HR Officer | 60 | Human resources management. |
| operations_user | Operations User | 40 | Daily operational tasks (default role for new users). |
| auditor | Read-Only Auditor | 20 | View-only access for auditing purposes. |

## Permission matrix (63 permissions)

| Permission | super_admin | admin | manager | finance_officer | hr_officer | operations_user | auditor |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `dashboard.view` | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| `fleet.view` | ✓ | ✓ | ✓ |  |  | ✓ | ✓ |
| `fleet.create` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `fleet.edit` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `fleet.delete` | ✓ | ✓ | ✓ |  |  |  |  |
| `fleet.approve` | ✓ | ✓ | ✓ |  |  |  |  |
| `trips.view` | ✓ | ✓ | ✓ |  |  | ✓ | ✓ |
| `trips.create` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `trips.edit` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `trips.delete` | ✓ | ✓ | ✓ |  |  |  |  |
| `trips.approve` | ✓ | ✓ | ✓ |  |  |  |  |
| `workshop.view` | ✓ | ✓ | ✓ |  |  | ✓ | ✓ |
| `workshop.create` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `workshop.edit` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `workshop.delete` | ✓ | ✓ | ✓ |  |  |  |  |
| `workshop.approve` | ✓ | ✓ | ✓ |  |  |  |  |
| `fuel.view` | ✓ | ✓ | ✓ |  |  | ✓ | ✓ |
| `fuel.create` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `fuel.edit` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `fuel.delete` | ✓ | ✓ |  |  |  |  |  |
| `fuel.approve` | ✓ | ✓ |  |  |  |  |  |
| `tracking.view` | ✓ | ✓ | ✓ |  |  | ✓ | ✓ |
| `tracking.view_real_time` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `tracking.manage_devices` | ✓ | ✓ |  |  |  |  |  |
| `hr.view` | ✓ | ✓ | ✓ |  | ✓ |  | ✓ |
| `hr.create` | ✓ | ✓ | ✓ |  | ✓ |  |  |
| `hr.edit` | ✓ | ✓ | ✓ |  | ✓ |  |  |
| `hr.delete` | ✓ | ✓ |  |  | ✓ |  |  |
| `hr.approve` | ✓ | ✓ |  |  |  |  |  |
| `customers.view` | ✓ | ✓ | ✓ |  |  | ✓ | ✓ |
| `customers.create` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `customers.edit` | ✓ | ✓ | ✓ |  |  | ✓ |  |
| `customers.delete` | ✓ | ✓ |  |  |  |  |  |
| `inventory.view` | ✓ | ✓ | ✓ |  |  | ✓ | ✓ |
| `inventory.create` | ✓ | ✓ |  |  |  |  |  |
| `inventory.edit` | ✓ | ✓ |  |  |  |  |  |
| `inventory.delete` | ✓ | ✓ |  |  |  |  |  |
| `inventory.adjust` | ✓ | ✓ |  |  |  | ✓ |  |
| `finance.view` | ✓ | ✓ | ✓ | ✓ |  |  | ✓ |
| `finance.create` | ✓ | ✓ |  | ✓ |  |  |  |
| `finance.edit` | ✓ | ✓ |  | ✓ |  |  |  |
| `finance.delete` | ✓ | ✓ |  | ✓ |  |  |  |
| `finance.approve` | ✓ | ✓ |  | ✓ |  |  |  |
| `finance.reconcile` | ✓ | ✓ |  | ✓ |  |  |  |
| `accounting.view` | ✓ | ✓ | ✓ | ✓ |  |  | ✓ |
| `accounting.create` | ✓ | ✓ |  | ✓ |  |  |  |
| `accounting.edit` | ✓ | ✓ |  | ✓ |  |  |  |
| `accounting.delete` | ✓ | ✓ |  |  |  |  |  |
| `accounting.post_journal` | ✓ | ✓ |  | ✓ |  |  |  |
| `accounting.close_period` | ✓ | ✓ |  |  |  |  |  |
| `reports.view` | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| `reports.export` | ✓ | ✓ | ✓ | ✓ | ✓ |  | ✓ |
| `reports.schedule` | ✓ | ✓ |  |  |  |  |  |
| `settings.view` | ✓ | ✓ |  |  |  |  |  |
| `settings.edit` | ✓ | ✓ |  |  |  |  |  |
| `settings.backup_restore` | ✓ |  |  |  |  |  |  |
| `admin_users.view` | ✓ | ✓ |  |  |  |  |  |
| `admin_users.create` | ✓ | ✓ |  |  |  |  |  |
| `admin_users.edit` | ✓ | ✓ |  |  |  |  |  |
| `admin_users.delete` | ✓ | ✓ |  |  |  |  |  |
| `admin_users.manage_roles` | ✓ | ✓ |  |  |  |  |  |
| `admin_logs.view` | ✓ | ✓ |  |  |  |  | ✓ |
| `admin_logs.export` | ✓ |  |  |  |  |  |  |

Counts: super_admin 63, admin 61, manager 32, finance_officer 13, hr_officer 7, operations_user 21, auditor 14.
