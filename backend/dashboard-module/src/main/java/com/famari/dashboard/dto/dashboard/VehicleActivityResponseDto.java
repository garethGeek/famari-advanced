package com.famari.dashboard.dto.dashboard;

import com.famari.dashboard.enums.dashboard.VehicleActivityStatus;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One row of the dashboard "Fleet Activity" table (PHP getVehicleActivities).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleActivityResponseDto {

    private Long vehicleId;
    private String registrationNumber;
    /** Make and model. */
    private String vehicleName;
    /** Driver of the vehicle's latest trip; null when unassigned. */
    private String driverName;
    private VehicleActivityStatus status;
    /** The vehicle's own status (enum name). */
    private String vehicleStatus;
    /** SCHEDULED or IN_PROGRESS trips of this vehicle. */
    private long activeTrips;
    /** Creation time of the latest trip; null when the vehicle has no trips. */
    private LocalDateTime lastActivityAt;
    /** Insurance, fitness or registration expires within 30 days (or already expired). */
    private boolean maintenanceDue;
}
