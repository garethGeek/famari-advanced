package com.famari.notification.controller.sms;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.exception.BadRequestException;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PhoneNumberUtil;
import com.famari.notification.dto.sms.SmsApiSettingsRequestDto;
import com.famari.notification.dto.sms.SmsNotificationSettingsRequestDto;
import com.famari.notification.dto.sms.SmsResultDto;
import com.famari.notification.dto.sms.SmsSettingsResponseDto;
import com.famari.notification.dto.sms.SmsTemplatesRequestDto;
import com.famari.notification.dto.sms.TestSmsRequestDto;
import com.famari.notification.service.sms.SmsService;
import com.famari.notification.service.sms.SmsSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Settings > SMS (PHP settings/sms routes).
 */
@Tag(name = "Settings - SMS")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/settings/sms")
public class SmsSettingsController {

    private final SmsSettingService smsSettingService;
    private final SmsService smsService;

    @Operation(summary = "Gateway settings, notification switches and templates")
    @RequiredPermission(PermissionCode.SETTINGS_VIEW)
    @GetMapping
    public Response<SmsSettingsResponseDto> get() {
        return Response.success(smsSettingService.getSettings());
    }

    @Operation(summary = "Update gateway settings (empty password/token keeps the stored value)")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PutMapping("/api")
    public Response<SmsSettingsResponseDto> updateApi(@Valid @RequestBody SmsApiSettingsRequestDto request) {
        return Response.success(smsSettingService.updateApiSettings(request), "SMS API settings updated successfully.");
    }

    @Operation(summary = "Switch automatic SMS notifications on/off")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PutMapping("/notifications")
    public Response<SmsSettingsResponseDto> updateNotifications(@Valid @RequestBody SmsNotificationSettingsRequestDto request) {
        return Response.success(smsSettingService.updateNotificationSettings(request), "SMS notification settings updated successfully.");
    }

    @Operation(summary = "Update message templates")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PutMapping("/templates")
    public Response<SmsSettingsResponseDto> updateTemplates(@Valid @RequestBody SmsTemplatesRequestDto request) {
        return Response.success(smsSettingService.updateTemplates(request), "SMS templates updated successfully.");
    }

    @Operation(summary = "Send a test SMS")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PostMapping("/test")
    public Response<SmsResultDto> test(@Valid @RequestBody TestSmsRequestDto request) {
        // PHP sent the test to whatever was typed; reject numbers the gateway cannot deliver to
        if (!PhoneNumberUtil.isValidTanzanian(request.getPhoneNumber())) {
            throw new BadRequestException("Enter a valid Tanzanian phone number, e.g. 0712345678 or +255712345678.");
        }
        SmsResultDto result = smsService.sendSms(request.getPhoneNumber(), request.getTestMessage());
        return result.isSuccess()
                ? Response.success(result, "Test SMS sent successfully!")
                : new Response<>(false, com.famari.common.constants.ResponseCode.EXTERNAL_SERVICE_ERROR,
                "Failed to send test SMS: " + result.getError(), result);
    }

    @Operation(summary = "Check the SMS balance")
    @RequiredPermission(PermissionCode.SETTINGS_VIEW)
    @GetMapping("/balance")
    public Response<SmsResultDto> balance() {
        SmsResultDto result = smsService.checkBalance();
        return result.isSuccess()
                ? Response.success(result)
                : new Response<>(false, com.famari.common.constants.ResponseCode.EXTERNAL_SERVICE_ERROR,
                "Balance check failed: " + result.getError(), result);
    }
}
