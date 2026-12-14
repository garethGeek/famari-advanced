package com.famari.notification.dto.sms;

import com.famari.notification.enums.sms.SmsNotificationType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.EnumMap;
import java.util.Map;

/**
 * Every template is required and at most 500 characters (PHP validation).
 */
@Getter
@Setter
@NoArgsConstructor
public class SmsTemplatesRequestDto {

    @NotNull
    private Map<SmsNotificationType, String> templates = new EnumMap<>(SmsNotificationType.class);
}
