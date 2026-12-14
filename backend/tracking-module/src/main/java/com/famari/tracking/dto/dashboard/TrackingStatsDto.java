package com.famari.tracking.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stat cards of the tracking dashboard (PHP VehicleTrackingController@index $stats).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingStatsDto {

    private long totalVehicles;
    /** Vehicles that have a tracking device. */
    private long trackedVehicles;
    /** Devices that communicated within the online window. */
    private long onlineDevices;
    /** Vehicle trips with status ONGOING. */
    private long activeTrips;
}
