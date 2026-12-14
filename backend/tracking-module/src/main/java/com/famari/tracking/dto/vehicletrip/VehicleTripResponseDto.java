package com.famari.tracking.dto.vehicletrip;

import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A tracked vehicle trip.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleTripResponseDto {

    private Long id;
    private Long vehicleId;
    private String vehicleRegistrationNumber;
    /** "Make Model". */
    private String vehicleName;
    private Long driverId;
    private String driverName;
    private Long trackingDeviceId;
    private String deviceId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal startLatitude;
    private BigDecimal startLongitude;
    /** Start location / origin. */
    private String startAddress;
    private BigDecimal endLatitude;
    private BigDecimal endLongitude;
    /** End location / destination. */
    private String endAddress;
    private BigDecimal distanceKm;
    /** End - start; for a trip without end time, start until now. */
    private long durationMinutes;
    /** True when the trip has no end time yet. */
    private boolean inProgress;
    private Integer maxSpeed;
    private Integer avgSpeed;
    private BigDecimal fuelStart;
    private BigDecimal fuelEnd;
    private BigDecimal fuelConsumed;
    /** km per litre (distance / fuel consumed). */
    private BigDecimal fuelEfficiency;
    private Integer idleTimeMinutes;
    private Integer engineHours;
    private VehicleTripStatus status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
