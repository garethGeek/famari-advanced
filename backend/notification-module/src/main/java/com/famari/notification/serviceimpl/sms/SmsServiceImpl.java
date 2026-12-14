package com.famari.notification.serviceimpl.sms;

import com.famari.common.util.JsonUtil;
import com.famari.common.util.PhoneNumberUtil;
import com.famari.common.util.StringUtil;
import com.famari.notification.config.SmsProperties;
import com.famari.notification.dto.sms.SmsResultDto;
import com.famari.notification.entity.sms.SmsSetting;
import com.famari.notification.enums.sms.SmsNotificationType;
import com.famari.notification.service.sms.SmsService;
import com.famari.notification.service.sms.SmsSettingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsServiceImpl implements SmsService {

    private static final DateTimeFormatter COMPLETION_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SmsSettingService smsSettingService;
    private final SmsProperties smsProperties;

    @Override
    public SmsResultDto sendSms(String phoneNumber, String message) {
        return sendSms(phoneNumber, message, null);
    }

    @Override
    public SmsResultDto sendSms(String phoneNumber, String message, String sender) {
        String phone = PhoneNumberUtil.toInternational(phoneNumber);
        if (phone == null) {
            return SmsResultDto.failed("Phone number is empty");
        }
        return post(List.of(phone), message, sender, smsProperties.getTimeoutSeconds());
    }

    @Override
    public SmsResultDto sendBulkSms(List<String> phoneNumbers, String message) {
        List<String> phones = phoneNumbers.stream().map(PhoneNumberUtil::toInternational).filter(p -> p != null).toList();
        if (phones.isEmpty()) {
            return SmsResultDto.failed("No valid phone numbers");
        }
        return post(phones, message, null, smsProperties.getBulkTimeoutSeconds());
    }

    @Override
    public SmsResultDto sendNotification(SmsNotificationType type, String phoneNumber, Map<String, String> placeholders) {
        SmsSetting setting = smsSettingService.current();
        if (!smsSettingService.isEnabled(setting, type)) {
            return SmsResultDto.failed(type + " SMS notifications are disabled");
        }
        String message = smsSettingService.template(setting, type);
        for (Map.Entry<String, String> e : placeholders.entrySet()) {
            message = message.replace("{" + e.getKey() + "}", e.getValue() == null ? "" : e.getValue());
        }
        return sendSms(phoneNumber, message);
    }

    @Override
    public SmsResultDto sendMaintenanceAssignmentSms(String phoneNumber, Map<String, String> details) {
        String description = valueOr(details, "description", "N/A");
        if (description.length() > 100) {
            description = description.substring(0, 100) + "...";
        }
        Map<String, String> p = new HashMap<>();
        p.put("vehicle", valueOr(details, "vehicle", "N/A"));
        p.put("priority", valueOr(details, "priority", "N/A"));
        p.put("description", description);
        String scheduled = details.get("scheduled_date");
        p.put("scheduled_date", StringUtil.hasText(scheduled) ? "Scheduled: " + scheduled : "");
        return sendNotification(SmsNotificationType.MAINTENANCE_ASSIGNMENT, phoneNumber, p);
    }

    @Override
    public SmsResultDto sendPartsApprovalSms(String phoneNumber, Map<String, String> details) {
        Map<String, String> p = new HashMap<>();
        p.put("request_id", valueOr(details, "request_id", "N/A"));
        p.put("vehicle", valueOr(details, "vehicle", "N/A"));
        return sendNotification(SmsNotificationType.PARTS_APPROVAL, phoneNumber, p);
    }

    @Override
    public SmsResultDto sendPartsShortageAlert(String phoneNumber, Map<String, String> details) {
        Map<String, String> p = new HashMap<>();
        p.put("part_name", valueOr(details, "part_name", "N/A"));
        p.put("current_stock", valueOr(details, "current_stock", "N/A"));
        p.put("minimum_stock", valueOr(details, "minimum_stock", "N/A"));
        return sendNotification(SmsNotificationType.PARTS_SHORTAGE, phoneNumber, p);
    }

    @Override
    public SmsResultDto sendMaintenanceCompletionSms(String phoneNumber, Map<String, String> details) {
        Map<String, String> p = new HashMap<>();
        p.put("vehicle", valueOr(details, "vehicle", "N/A"));
        p.put("technician", valueOr(details, "technician", "N/A"));
        p.put("status", valueOr(details, "status", "N/A"));
        String cost = details.get("cost");
        p.put("cost", StringUtil.hasText(cost) ? "Cost: " + cost : "");
        return sendNotification(SmsNotificationType.MAINTENANCE_COMPLETION, phoneNumber, p);
    }

    @Override
    public SmsResultDto sendTripAssignmentSms(String phoneNumber, Map<String, String> details) {
        Map<String, String> p = new HashMap<>();
        p.put("driver_name", valueOr(details, "driver_name", "N/A"));
        p.put("vehicle", valueOr(details, "vehicle", "N/A"));
        p.put("origin", valueOr(details, "origin", "N/A"));
        p.put("destination", valueOr(details, "destination", "N/A"));
        p.put("departure_time", valueOr(details, "departure_time", "N/A"));
        String customer = details.get("customer");
        p.put("customer", StringUtil.hasText(customer) ? "Customer: " + customer : "");
        return sendNotification(SmsNotificationType.TRIP_ASSIGNMENT, phoneNumber, p);
    }

    @Override
    public SmsResultDto sendTripUpdateSms(String phoneNumber, Map<String, String> details) {
        Map<String, String> p = new HashMap<>();
        p.put("origin", valueOr(details, "origin", "N/A"));
        p.put("destination", valueOr(details, "destination", "N/A"));
        p.put("vehicle", valueOr(details, "vehicle", "N/A"));
        p.put("status", valueOr(details, "status", "N/A"));
        p.put("update_message", valueOr(details, "update_message", ""));
        return sendNotification(SmsNotificationType.TRIP_UPDATE, phoneNumber, p);
    }

    @Override
    public SmsResultDto sendTripCompletionSms(String phoneNumber, Map<String, String> details) {
        Map<String, String> p = new HashMap<>();
        p.put("origin", valueOr(details, "origin", "N/A"));
        p.put("destination", valueOr(details, "destination", "N/A"));
        p.put("driver_name", valueOr(details, "driver_name", "N/A"));
        p.put("vehicle", valueOr(details, "vehicle", "N/A"));
        p.put("completion_time", valueOr(details, "completion_time", LocalDateTime.now().format(COMPLETION_FORMAT)));
        return sendNotification(SmsNotificationType.TRIP_COMPLETION, phoneNumber, p);
    }

    @Override
    public SmsResultDto checkBalance() {
        SmsSetting s = smsSettingService.current();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("username", nullToEmpty(s.getUsername()));
        form.add("password", nullToEmpty(s.getPassword()));
        // Same guess as PHP: the balance endpoint is the send URL with "send-sms" replaced by "balance"
        return call(siblingUrl(s.getBaseUrl(), "balance"), s, form, smsProperties.getTimeoutSeconds());
    }

    @Override
    public SmsResultDto getDeliveryStatus(String messageId) {
        SmsSetting s = smsSettingService.current();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("username", nullToEmpty(s.getUsername()));
        form.add("password", nullToEmpty(s.getPassword()));
        form.add("message_id", messageId);
        // PHP appended "status" straight onto the send URL (".../send-smsstatus"). Use the same rule as the balance call.
        return call(siblingUrl(s.getBaseUrl(), "status"), s, form, smsProperties.getBulkTimeoutSeconds());
    }

    /** ".../api/send-sms" -> ".../api/<endpoint>"; any other URL gets "/<endpoint>" appended. */
    private static String siblingUrl(String baseUrl, String endpoint) {
        String url = nullToEmpty(baseUrl);
        if (url.contains("send-sms")) {
            return url.replace("send-sms", endpoint);
        }
        return url.endsWith("/") ? url + endpoint : url + "/" + endpoint;
    }

    private SmsResultDto post(List<String> phones, String message, String sender, int timeoutSeconds) {
        SmsSetting s = smsSettingService.current();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("username", nullToEmpty(s.getUsername()));
        form.add("password", nullToEmpty(s.getPassword()));
        form.add("sender", StringUtil.hasText(sender) ? sender : s.getSenderId());
        // PHP/Guzzle form encoding of an array: receiver[0]=...&receiver[1]=...
        for (int i = 0; i < phones.size(); i++) {
            form.add("receiver[" + i + "]", phones.get(i));
        }
        form.add("message", message);
        log.info("Sending SMS to {} recipient(s) via {}", phones.size(), s.getBaseUrl());
        SmsResultDto result = call(s.getBaseUrl(), s, form, timeoutSeconds);
        if (result.isSuccess()) {
            log.info("SMS sent to {}", phones);
        } else {
            log.error("SMS to {} failed: {}", phones, result.getError());
        }
        return result;
    }

    private SmsResultDto call(String url, SmsSetting s, MultiValueMap<String, String> form, int timeoutSeconds) {
        if (StringUtil.isBlank(s.getUsername()) && StringUtil.isBlank(s.getToken())) {
            return SmsResultDto.failed("SMS gateway is not configured (Settings > SMS)");
        }
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
            factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));
            ResponseEntity<String> response = RestClient.builder().requestFactory(factory).build()
                    .post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + nullToEmpty(s.getToken()))
                    .body(form)
                    .retrieve()
                    .toEntity(String.class);
            return SmsResultDto.ok(parse(response.getBody()));
        } catch (RestClientResponseException ex) {
            return SmsResultDto.failed("Gateway returned status " + ex.getStatusCode().value() + ": " + ex.getResponseBodyAsString());
        } catch (Exception ex) {
            return SmsResultDto.failed(ex.getMessage());
        }
    }

    private Object parse(String body) {
        if (StringUtil.isBlank(body)) {
            return null;
        }
        try {
            return JsonUtil.fromJson(body, Object.class);
        } catch (RuntimeException ex) {
            return body;
        }
    }

    private static String valueOr(Map<String, String> map, String key, String fallback) {
        String v = map.get(key);
        return StringUtil.hasText(v) ? v : fallback;
    }

    private static String nullToEmpty(String v) {
        return v == null ? "" : v;
    }
}
