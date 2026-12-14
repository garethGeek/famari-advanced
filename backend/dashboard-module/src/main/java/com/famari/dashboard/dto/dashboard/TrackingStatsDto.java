package com.famari.dashboard.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * GPS tracking (PHP stats: total_devices, online_devices, tracked_vehicles, fuel_sensors, active_vehicle_trips).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingStatsDto {

    private long totalDevices;
    /** Active devices that communicated within onlineWindowMinutes. */
    private long onlineDevices;
    private int onlineWindowMinutes;
    /** Vehicles with at least one tracking device. */
    private long trackedVehicles;
    /** Fuel sensors with status ACTIVE. */
    private long activeFuelSensors;
    /** GPS vehicle trips still ONGOING. */
    private long activeVehicleTrips;
}
