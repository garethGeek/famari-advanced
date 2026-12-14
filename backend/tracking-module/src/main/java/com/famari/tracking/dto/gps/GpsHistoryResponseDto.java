package com.famari.tracking.dto.gps;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * GPS history of a vehicle or device for a time range, oldest point first.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GpsHistoryResponseDto {

    private Long vehicleId;
    private String vehicleRegistrationNumber;
    private Long trackingDeviceId;
    private String deviceId;
    private LocalDateTime from;
    private LocalDateTime to;
    /** Points stored for the range. */
    private long totalPoints;
    /** True when more points exist than were returned (limit reached). */
    private boolean truncated;
    /** Calculated from the returned points. */
    private GpsTrackStatsDto stats;
    private List<GpsPointDto> points;
}
