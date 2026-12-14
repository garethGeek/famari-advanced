package com.famari.notification.constants;

import com.famari.notification.enums.sms.SmsNotificationType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Default SMS templates (from PHP config/sms.php, with the company name corrected from
 * "BELIEVETECH" to "FAMARI"). Placeholders in {braces} are replaced when sending.
 */
public final class SmsTemplates {

    private SmsTemplates() {
    }

    public static final Map<SmsNotificationType, String> DEFAULTS = new EnumMap<>(SmsNotificationType.class);

    static {
        DEFAULTS.put(SmsNotificationType.MAINTENANCE_ASSIGNMENT,
                "FAMARI MAINTENANCE ALERT\n\nVehicle: {vehicle}\nPriority: {priority}\nDescription: {description}\n{scheduled_date}\n\nPlease log into the system to view full details.");
        DEFAULTS.put(SmsNotificationType.PARTS_APPROVAL,
                "FAMARI PARTS APPROVED\n\nRequest: #{request_id}\nVehicle: {vehicle}\nParts approved for pickup.\n\nPlease proceed with maintenance work.");
        DEFAULTS.put(SmsNotificationType.PARTS_SHORTAGE,
                "FAMARI PARTS SHORTAGE ALERT\n\nPart: {part_name}\nCurrent Stock: {current_stock}\nMinimum Required: {minimum_stock}\n\nPurchase order may be required.");
        DEFAULTS.put(SmsNotificationType.MAINTENANCE_COMPLETION,
                "FAMARI MAINTENANCE COMPLETED\n\nVehicle: {vehicle}\nCompleted by: {technician}\nStatus: {status}\n{cost}\n\nVehicle is ready for service.");
        DEFAULTS.put(SmsNotificationType.TRIP_ASSIGNMENT,
                "FAMARI TRIP ASSIGNMENT\n\nDriver: {driver_name}\nVehicle: {vehicle}\nRoute: {origin} -> {destination}\nDeparture: {departure_time}\n{customer}\n\nSafe travels!");
        DEFAULTS.put(SmsNotificationType.TRIP_UPDATE,
                "FAMARI TRIP UPDATE\n\nTrip: {origin} -> {destination}\nVehicle: {vehicle}\nStatus: {status}\n{update_message}\n\nPlease check the system for details.");
        DEFAULTS.put(SmsNotificationType.TRIP_COMPLETION,
                "FAMARI TRIP COMPLETED\n\nRoute: {origin} -> {destination}\nDriver: {driver_name}\nVehicle: {vehicle}\nCompleted: {completion_time}\n\nThank you for safe driving!");
    }
}
