package com.famari.uaa.constants;

import com.famari.common.constants.AppConstants;

/**
 * Security constants: endpoints open without a token and token claim names.
 */
public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String CLAIM_EMAIL = "email";
    public static final String CLAIM_NAME = "name";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_VERSION = "ver";
    public static final String CLAIM_TYPE = "typ";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";
    public static final String ISSUER = "famari-advanced";

    /** Password rule: at least 8 characters with at least one letter and one number. */
    public static final String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d).{8,100}$";
    public static final String PASSWORD_MESSAGE = "Password must be 8-100 characters and contain at least one letter and one number";

    /** Request attribute holding why the token was rejected (read by the entry point). */
    public static final String AUTH_ERROR_ATTRIBUTE = "famari.auth.error";

    public static final String AUTH_BASE = AppConstants.API_V1 + "/auth";

    /** Open to everybody. More can be added with app.security.public-paths. */
    public static final String[] PUBLIC_PATHS = {
            AUTH_BASE + "/login",
            AUTH_BASE + "/refresh",
            AUTH_BASE + "/register",
            AUTH_BASE + "/forgot-password",
            AUTH_BASE + "/reset-password",
            AUTH_BASE + "/verify-email",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/error"
    };

    /** A logged-in user whose email is not verified may only use these (PHP 'verified' middleware). */
    public static final String[] UNVERIFIED_ALLOWED_PATHS = {
            AUTH_BASE + "/**",
            AppConstants.API_V1 + "/profile",
            AppConstants.API_V1 + "/profile/**"
    };

    /** Paths a user who must change the password may still call (sign-in/out, own profile, the change itself). */
    public static final String[] PASSWORD_CHANGE_ALLOWED_PATHS = UNVERIFIED_ALLOWED_PATHS;
}
