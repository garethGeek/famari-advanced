package com.famari.notification.dto.sms;

import com.famari.notification.enums.sms.SmsNotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

/**
 * SMS settings for the settings page. The password and token are never returned.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsSettingsResponseDto {

    private String baseUrl;
    private String username;
    private boolean hasPassword;
    private boolean hasToken;
    private String senderId;
    private Map<SmsNotificationType, Boolean> notifications;
    private Map<SmsNotificationType, String> templates;
}
