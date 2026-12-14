package com.famari.uaa.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * General "app.*" settings used by the UAA module (frontend links, mail, first admin account).
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /** Base URL of the Angular app, used in email links. */
    private String frontendUrl = "http://localhost:4200";

    private Mail mail = new Mail();

    private Seed seed = new Seed();

    @Getter
    @Setter
    public static class Mail {
        /** false = write emails to the log instead of sending them (PHP MAIL_MAILER=log). */
        private boolean enabled = false;
        private String from = "no-reply@famari.co.tz";
    }

    @Getter
    @Setter
    public static class Seed {
        private Admin admin = new Admin();
    }

    @Getter
    @Setter
    public static class Admin {
        private String name = "Admin User";
        private String email = "admin@famari.com";
        /** When blank, a random password is generated and written once to the log. */
        private String password;
    }
}
