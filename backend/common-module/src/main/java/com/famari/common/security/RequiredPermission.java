package com.famari.common.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Names the permission(s) an endpoint will need (constants from PermissionCode).
 * <p>
 * IDENTIFICATION ONLY - NOT ENFORCED YET. Today every logged-in user can call every endpoint.
 * To enforce later, add an aspect (or replace with {@code @PreAuthorize("hasAuthority('fleet.create')")});
 * the JWT filter already puts each user's permission names in the security context as authorities.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface RequiredPermission {

    /** Permission names; when several are given, any one of them will be enough. */
    String[] value();
}
