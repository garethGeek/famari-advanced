package com.famari.workshop.serviceimpl.schedule;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Service interval per maintenance type (PHP WorkshopController::calculateNextServiceDate).
 * Unknown types use 6 months.
 */
final class ServiceIntervals {

    private static final int DEFAULT_MONTHS = 6;

    private static final Map<String, Integer> MONTHS = Map.of(
            "oil_change", 3,
            "tire_rotation", 6,
            "tire_replacement", 24,
            "brake_service", 12,
            "engine_service", 12,
            "inspection", 6,
            "transmission_service", 24,
            "coolant_flush", 24,
            "filter_replacement", 6,
            "general_maintenance", 6);

    private ServiceIntervals() {
    }

    static LocalDateTime nextServiceDate(String scheduleType, LocalDateTime scheduledDate) {
        return scheduledDate.plusMonths(MONTHS.getOrDefault(scheduleType, DEFAULT_MONTHS));
    }
}
