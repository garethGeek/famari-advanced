package com.famari.uaa.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Settings under "app.security" in application.yml.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    private Jwt jwt = new Jwt();

    /** Failed logins allowed before the account is locked (PHP: 5). */
    private int maxFailedAttempts = 5;

    /** How long the account stays locked. */
    private int lockMinutes = 15;

    /** Same as PHP's 'verified' middleware: unverified users can only use auth/profile endpoints. */
    private boolean requireVerifiedEmail = true;

    /** Allow the public /auth/register endpoint (PHP Breeze registration). */
    private boolean allowRegistration = true;

    private int passwordResetMinutes = 60;

    private int emailVerificationMinutes = 60;

    /** Extra endpoints that need no token, e.g. /api/v1/tracking/gps-data. */
    private List<String> publicPaths = new ArrayList<>();

    @Getter
    @Setter
    public static class Jwt {
        /** HMAC secret, at least 32 characters. Set with the JWT_SECRET environment variable. */
        private String secret;
        private long accessTokenMinutes = 480;
        private long refreshTokenDays = 7;
    }
}
