package com.famari.common.security;

import java.util.Optional;

/**
 * Gives any module access to the user making the current request.
 */
public interface LoggedUser {

    /** The current user, or empty when the request is anonymous (login, device callbacks, schedulers). */
    Optional<AuthenticatedUser> getInfo();

    /** The current user, or an UnauthorizedException when nobody is logged in. */
    AuthenticatedUser require();

    /** users.id of the current user, or null. */
    Long getId();

    /** Email of the current user, or "SYSTEM" when nobody is logged in. */
    String getUsername();
}
