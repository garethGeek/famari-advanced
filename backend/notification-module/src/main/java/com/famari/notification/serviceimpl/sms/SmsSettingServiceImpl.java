package com.famari.notification.serviceimpl.sms;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.util.StringUtil;
import com.famari.notification.config.SmsProperties;
import com.famari.notification.constants.SmsTemplates;
import com.famari.notification.dto.sms.SmsApiSettingsRequestDto;
import com.famari.notification.dto.sms.SmsNotificationSettingsRequestDto;
import com.famari.notification.dto.sms.SmsSettingsResponseDto;
import com.famari.notification.dto.sms.SmsTemplatesRequestDto;
import com.famari.notification.entity.sms.SmsSetting;
import com.famari.notification.enums.sms.SmsNotificationType;
import com.famari.notification.repository.sms.SmsSettingRepository;
import com.famari.notification.service.sms.SmsSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SmsSettingServiceImpl implements SmsSettingService {

    private final SmsSettingRepository smsSettingRepository;
    private final SmsProperties smsProperties;
    private final AuditTrail auditTrail;

    @Override
    @Transactional
    public SmsSettingsResponseDto getSettings() {
        return toDto(current());
    }

    @Override
    @Transactional
    public SmsSettingsResponseDto updateApiSettings(SmsApiSettingsRequestDto request) {
        SmsSetting s = current();
        s.setBaseUrl(request.getBaseUrl().trim());
        s.setUsername(request.getUsername().trim());
        if (StringUtil.hasText(request.getPassword())) {
            s.setPassword(request.getPassword());
        }
        if (StringUtil.hasText(request.getToken())) {
            s.setToken(request.getToken().trim());
        }
        s.setSenderId(request.getSenderId().trim());
        smsSettingRepository.save(s);
        auditTrail.log("settings.sms_api_updated", "SmsSetting", s.getId(), Map.of("base_url", s.getBaseUrl(), "sender_id", s.getSenderId()));
        return toDto(s);
    }

    @Override
    @Transactional
    public SmsSettingsResponseDto updateNotificationSettings(SmsNotificationSettingsRequestDto request) {
        SmsSetting s = current();
        Map<SmsNotificationType, Boolean> n = request.getNotifications();
        s.setMaintenanceAssignmentEnabled(Boolean.TRUE.equals(n.get(SmsNotificationType.MAINTENANCE_ASSIGNMENT)));
        s.setPartsApprovalEnabled(Boolean.TRUE.equals(n.get(SmsNotificationType.PARTS_APPROVAL)));
        s.setPartsShortageEnabled(Boolean.TRUE.equals(n.get(SmsNotificationType.PARTS_SHORTAGE)));
        s.setMaintenanceCompletionEnabled(Boolean.TRUE.equals(n.get(SmsNotificationType.MAINTENANCE_COMPLETION)));
        s.setTripAssignmentEnabled(Boolean.TRUE.equals(n.get(SmsNotificationType.TRIP_ASSIGNMENT)));
        s.setTripUpdateEnabled(Boolean.TRUE.equals(n.get(SmsNotificationType.TRIP_UPDATE)));
        s.setTripCompletionEnabled(Boolean.TRUE.equals(n.get(SmsNotificationType.TRIP_COMPLETION)));
        smsSettingRepository.save(s);
        auditTrail.log("settings.sms_notifications_updated", "SmsSetting", s.getId(), n);
        return toDto(s);
    }

    @Override
    @Transactional
    public SmsSettingsResponseDto updateTemplates(SmsTemplatesRequestDto request) {
        Map<SmsNotificationType, String> t = request.getTemplates();
        for (SmsNotificationType type : SmsNotificationType.values()) {
            String value = t.get(type);
            if (StringUtil.isBlank(value)) {
                throw new BadRequestException("Template " + type + " is required");
            }
            if (value.length() > 500) {
                throw new BadRequestException("Template " + type + " may not be longer than 500 characters");
            }
        }
        SmsSetting s = current();
        s.setMaintenanceAssignmentTemplate(t.get(SmsNotificationType.MAINTENANCE_ASSIGNMENT));
        s.setPartsApprovalTemplate(t.get(SmsNotificationType.PARTS_APPROVAL));
        s.setPartsShortageTemplate(t.get(SmsNotificationType.PARTS_SHORTAGE));
        s.setMaintenanceCompletionTemplate(t.get(SmsNotificationType.MAINTENANCE_COMPLETION));
        s.setTripAssignmentTemplate(t.get(SmsNotificationType.TRIP_ASSIGNMENT));
        s.setTripUpdateTemplate(t.get(SmsNotificationType.TRIP_UPDATE));
        s.setTripCompletionTemplate(t.get(SmsNotificationType.TRIP_COMPLETION));
        smsSettingRepository.save(s);
        auditTrail.log("settings.sms_templates_updated", "SmsSetting", s.getId(), null);
        return toDto(s);
    }

    @Override
    @Transactional
    public SmsSetting current() {
        return smsSettingRepository.findFirstByOrderByIdAsc().orElseGet(() -> {
            SmsSetting s = new SmsSetting();
            s.setBaseUrl(smsProperties.getBaseUrl());
            s.setUsername(smsProperties.getUsername());
            s.setPassword(smsProperties.getPassword());
            s.setToken(smsProperties.getToken());
            s.setSenderId(smsProperties.getSenderId());
            s.setMaintenanceAssignmentTemplate(SmsTemplates.DEFAULTS.get(SmsNotificationType.MAINTENANCE_ASSIGNMENT));
            s.setPartsApprovalTemplate(SmsTemplates.DEFAULTS.get(SmsNotificationType.PARTS_APPROVAL));
            s.setPartsShortageTemplate(SmsTemplates.DEFAULTS.get(SmsNotificationType.PARTS_SHORTAGE));
            s.setMaintenanceCompletionTemplate(SmsTemplates.DEFAULTS.get(SmsNotificationType.MAINTENANCE_COMPLETION));
            s.setTripAssignmentTemplate(SmsTemplates.DEFAULTS.get(SmsNotificationType.TRIP_ASSIGNMENT));
            s.setTripUpdateTemplate(SmsTemplates.DEFAULTS.get(SmsNotificationType.TRIP_UPDATE));
            s.setTripCompletionTemplate(SmsTemplates.DEFAULTS.get(SmsNotificationType.TRIP_COMPLETION));
            return smsSettingRepository.save(s);
        });
    }

    @Override
    public boolean isEnabled(SmsSetting s, SmsNotificationType type) {
        Boolean value = switch (type) {
            case MAINTENANCE_ASSIGNMENT -> s.getMaintenanceAssignmentEnabled();
            case PARTS_APPROVAL -> s.getPartsApprovalEnabled();
            case PARTS_SHORTAGE -> s.getPartsShortageEnabled();
            case MAINTENANCE_COMPLETION -> s.getMaintenanceCompletionEnabled();
            case TRIP_ASSIGNMENT -> s.getTripAssignmentEnabled();
            case TRIP_UPDATE -> s.getTripUpdateEnabled();
            case TRIP_COMPLETION -> s.getTripCompletionEnabled();
        };
        return Boolean.TRUE.equals(value);
    }

    @Override
    public String template(SmsSetting s, SmsNotificationType type) {
        return switch (type) {
            case MAINTENANCE_ASSIGNMENT -> s.getMaintenanceAssignmentTemplate();
            case PARTS_APPROVAL -> s.getPartsApprovalTemplate();
            case PARTS_SHORTAGE -> s.getPartsShortageTemplate();
            case MAINTENANCE_COMPLETION -> s.getMaintenanceCompletionTemplate();
            case TRIP_ASSIGNMENT -> s.getTripAssignmentTemplate();
            case TRIP_UPDATE -> s.getTripUpdateTemplate();
            case TRIP_COMPLETION -> s.getTripCompletionTemplate();
        };
    }

    private SmsSettingsResponseDto toDto(SmsSetting s) {
        Map<SmsNotificationType, Boolean> notifications = new EnumMap<>(SmsNotificationType.class);
        Map<SmsNotificationType, String> templates = new EnumMap<>(SmsNotificationType.class);
        for (SmsNotificationType type : SmsNotificationType.values()) {
            notifications.put(type, isEnabled(s, type));
            templates.put(type, template(s, type));
        }
        return SmsSettingsResponseDto.builder()
                .baseUrl(s.getBaseUrl())
                .username(s.getUsername())
                .hasPassword(StringUtil.hasText(s.getPassword()))
                .hasToken(StringUtil.hasText(s.getToken()))
                .senderId(s.getSenderId())
                .notifications(notifications)
                .templates(templates)
                .build();
    }
}
