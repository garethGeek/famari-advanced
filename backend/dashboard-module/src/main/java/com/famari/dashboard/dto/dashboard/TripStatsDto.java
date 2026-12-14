package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Trips (PHP stats: active_trips, completed_today, completed_this_month, total_distance). Periods use the trip's creation date, as in PHP.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripStatsDto {

    /** SCHEDULED or IN_PROGRESS trips. */
    private long activeTrips;
    private long completedToday;
    private long completedThisMonth;
    /** Kilometres of completed trips created this month. */
    private BigDecimal totalDistanceThisMonth;
}
