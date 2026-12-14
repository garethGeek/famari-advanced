package com.famari.tracking.dto.vehicletrip;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Totals of a set of trips (stat cards of the trips list and of the reports).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleTripSummaryDto {

    private long totalTrips;
    private BigDecimal totalDistance;
    private BigDecimal totalFuel;
    /** Total distance / total fuel (km/L); 0 when no fuel was recorded. */
    private BigDecimal avgEfficiency;
}
