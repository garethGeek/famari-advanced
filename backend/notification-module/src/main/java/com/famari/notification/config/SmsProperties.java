package com.famari.notification.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Initial OVAL SMS gateway settings (app.sms.*). They are copied into the sms_settings table on
 * first start; after that the Settings > SMS screen edits the table. No credentials are hard-coded.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.sms")
public class SmsProperties {

    private String baseUrl = "https://ovalbsms.co.tz/api/send-sms";
    private String username;
    private String password;
    private String token;
    private String senderId = "FAMARI";
    private int timeoutSeconds = 10;
    private int bulkTimeoutSeconds = 30;
}
