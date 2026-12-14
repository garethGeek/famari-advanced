package com.famari.notification.service.sms;

import com.famari.notification.dto.sms.SmsApiSettingsRequestDto;
import com.famari.notification.dto.sms.SmsNotificationSettingsRequestDto;
import com.famari.notification.dto.sms.SmsSettingsResponseDto;
import com.famari.notification.dto.sms.SmsTemplatesRequestDto;
import com.famari.notification.entity.sms.SmsSetting;
import com.famari.notification.enums.sms.SmsNotificationType;

/**
 * Settings > SMS (PHP SmsSettingsController).
 */
public interface SmsSettingService {

    SmsSettingsResponseDto getSettings();

    SmsSettingsResponseDto updateApiSettings(SmsApiSettingsRequestDto request);

    SmsSettingsResponseDto updateNotificationSettings(SmsNotificationSettingsRequestDto request);

    SmsSettingsResponseDto updateTemplates(SmsTemplatesRequestDto request);

    /** The stored row, created from app.sms.* defaults on first use. */
    SmsSetting current();

    boolean isEnabled(SmsSetting setting, SmsNotificationType type);

    String template(SmsSetting setting, SmsNotificationType type);
}
