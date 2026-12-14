package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Vehicles and drivers (PHP stats: total_vehicles, active_vehicles, vehicles_by_status, fleet_utilization, total_drivers, drivers_on_trips, driver_utilization).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FleetStatsDto {

    private long totalVehicles;
    /** Vehicles with status AVAILABLE (PHP active_vehicles). */
    private long activeVehicles;
    /** activeVehicles / totalVehicles * 100. */
    private BigDecimal fleetUtilization;
    /** Every vehicle status with its count (statuses without vehicles are included with 0). */
    private List<StatusCountDto> vehiclesByStatus;
    /** Drivers with status ACTIVE. */
    private long totalDrivers;
    /** Distinct drivers on an IN_PROGRESS trip. */
    private long driversOnTrips;
    /** driversOnTrips / totalDrivers * 100. */
    private BigDecimal driverUtilization;
}
