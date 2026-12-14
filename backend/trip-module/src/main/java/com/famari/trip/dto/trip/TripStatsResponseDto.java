package com.famari.trip.dto.trip;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Trip counts and totals, for all trips or one customer (PHP Customer::total_trips / total_revenue).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripStatsResponseDto {

    private long totalTrips;
    private long scheduled;
    private long inProgress;
    private long completed;
    private long cancelled;
    /** Sum of total_cost of trips that are not cancelled. */
    private BigDecimal totalRevenue;
    /** Sum of fuel_cost of trips that are not cancelled. */
    private BigDecimal totalFuelCost;
    /** Sum of distance (km) of trips that are not cancelled. */
    private BigDecimal totalDistance;
}
