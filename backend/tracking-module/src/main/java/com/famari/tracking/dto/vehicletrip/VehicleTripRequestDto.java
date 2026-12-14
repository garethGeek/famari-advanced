package com.famari.tracking.dto.vehicletrip;

import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Record a vehicle trip by hand (PHP VehicleTrackingController@storeTrip).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleTripRequestDto {

    @NotNull
    @Positive
    private Long vehicleId;

    /** Employee driving (vehicle_trips.driver_id references employees). Optional. */
    @Positive
    private Long driverId;

    @NotNull
    private LocalDateTime startTime;

    /** Must be after the start time. Leave empty for a trip still in progress. */
    private LocalDateTime endTime;

    /** Kilometres; when empty the distance is calculated from the vehicle's GPS points. */
    @DecimalMin("0")
    @DecimalMax("99999999.99")
    private BigDecimal distanceKm;

    /** Litres. */
    @DecimalMin("0")
    @DecimalMax("999999.99")
    private BigDecimal fuelConsumed;

    /** Defaults to ONGOING without an end time, COMPLETED with one. */
    private VehicleTripStatus status;

    /** Start location (stored as start_address). */
    @Size(max = 255)
    private String origin;

    /** End location (stored as end_address). */
    @Size(max = 255)
    private String destination;

    @Size(max = 5000)
    private String notes;
}
