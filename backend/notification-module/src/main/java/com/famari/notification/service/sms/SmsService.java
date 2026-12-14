package com.famari.notification.service.sms;

import com.famari.notification.dto.sms.SmsResultDto;
import com.famari.notification.enums.sms.SmsNotificationType;

import java.util.List;
import java.util.Map;

/**
 * OVAL Bulk SMS gateway (port of PHP App\Services\SmsService). Methods never throw; they return
 * SmsResultDto with success=false and the error, so a failed SMS never stops the business action.
 * Phone numbers are converted to 255XXXXXXXXX.
 */
public interface SmsService {

    SmsResultDto sendSms(String phoneNumber, String message);

    SmsResultDto sendSms(String phoneNumber, String message, String sender);

    SmsResultDto sendBulkSms(List<String> phoneNumbers, String message);

    /** Fills the template of the given type with placeholders; skipped (success=false) when the type is switched off. */
    SmsResultDto sendNotification(SmsNotificationType type, String phoneNumber, Map<String, String> placeholders);

    /** details: vehicle, priority, description (cut to 100 chars), scheduled_date (optional). */
    SmsResultDto sendMaintenanceAssignmentSms(String phoneNumber, Map<String, String> details);

    /** details: request_id, vehicle. */
    SmsResultDto sendPartsApprovalSms(String phoneNumber, Map<String, String> details);

    /** details: part_name, current_stock, minimum_stock. */
    SmsResultDto sendPartsShortageAlert(String phoneNumber, Map<String, String> details);

    /** details: vehicle, technician, status, cost (optional). */
    SmsResultDto sendMaintenanceCompletionSms(String phoneNumber, Map<String, String> details);

    /** details: driver_name, vehicle, origin, destination, departure_time, customer (optional). */
    SmsResultDto sendTripAssignmentSms(String phoneNumber, Map<String, String> details);

    /** details: origin, destination, vehicle, status, update_message (optional). */
    SmsResultDto sendTripUpdateSms(String phoneNumber, Map<String, String> details);

    /** details: origin, destination, driver_name, vehicle, completion_time (optional, default now). */
    SmsResultDto sendTripCompletionSms(String phoneNumber, Map<String, String> details);

    SmsResultDto checkBalance();

    SmsResultDto getDeliveryStatus(String messageId);
}
