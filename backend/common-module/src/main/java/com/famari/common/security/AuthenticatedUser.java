package com.famari.common.security;

import java.io.Serializable;
import java.util.List;

/**
 * The logged-in user as known from the JWT token. The UAA module's JWT filter puts this
 * object in the Spring Security context; any module can read it through {@link LoggedUser}
 * without depending on the UAA module.
 *
 * @param id    users.id
 * @param name  full name
 * @param email login email (also used as the auditor name in created_by / updated_by)
 * @param roles role names, e.g. super_admin, manager
 */
public record AuthenticatedUser(Long id, String name, String email, List<String> roles) implements Serializable {

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
