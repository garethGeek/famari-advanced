package com.famari.tracking.dto.gps;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Figures calculated from a list of GPS points (valid fixes only).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GpsTrackStatsDto {

    /** Sum of the haversine distances between consecutive points. */
    private BigDecimal distanceKm;
    private int maxSpeed;
    /** Distance / time between first and last point (km/h). */
    private int avgSpeed;
    private long durationMinutes;
    private int validPoints;
}
