package com.famari.tracking.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Per-vehicle totals of the summary report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleSummaryRowDto {

    private Long vehicleId;
    /** "Make Model". */
    private String vehicleName;
    private String registrationNumber;
    private long totalTrips;
    private BigDecimal totalDistance;
    private BigDecimal totalFuel;
    /** km/L. */
    private BigDecimal avgEfficiency;
    /** Sum of the durations of the finished trips. */
    private long totalDurationMinutes;
    /** "12h 30m". */
    private String totalDuration;
    /** Total distance / total hours of the finished trips (km/h). */
    private BigDecimal avgSpeed;
    /** Trips still ONGOING. */
    private long activeTrips;
}
