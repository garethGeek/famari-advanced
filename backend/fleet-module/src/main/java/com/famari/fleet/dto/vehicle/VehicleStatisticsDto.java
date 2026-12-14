package com.famari.fleet.dto.vehicle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * "Vehicle Statistics" tiles of the PHP vehicle detail page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleStatisticsDto {

    /** Current year minus the model year. */
    private int ageYears;
    private long totalTrips;
    /** Sum of fuel_records.liters for this vehicle. */
    private long fuelUsedLiters;
    private long fuelRecords;
    private long maintenanceRecords;
}
