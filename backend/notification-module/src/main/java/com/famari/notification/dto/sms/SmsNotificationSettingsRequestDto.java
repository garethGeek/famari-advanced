package com.famari.notification.dto.sms;

import com.famari.notification.enums.sms.SmsNotificationType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.EnumMap;
import java.util.Map;

/**
 * On/off switch per notification type; a missing type means "off" (same as an unticked PHP checkbox).
 */
@Getter
@Setter
@NoArgsConstructor
public class SmsNotificationSettingsRequestDto {

    @NotNull
    private Map<SmsNotificationType, Boolean> notifications = new EnumMap<>(SmsNotificationType.class);
}
