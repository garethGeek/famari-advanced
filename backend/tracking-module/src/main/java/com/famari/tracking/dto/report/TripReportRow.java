package com.famari.tracking.dto.report;

import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Light trip projection used to build the tracking reports (repository result, not an API response).
 */
public record TripReportRow(Long vehicleId, LocalDateTime startTime, LocalDateTime endTime,
                            BigDecimal distanceKm, BigDecimal fuelConsumed, VehicleTripStatus status) {
}
