package com.famari.tracking.dto.live;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Latest known position of a device / vehicle (PHP VehicleTrackingController@getLivePositions).
 * Position values come from the latest GPS record, falling back to the device's last stored values.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LivePositionDto {

    private Long trackingDeviceId;
    private String deviceId;
    private String deviceType;
    private Long vehicleId;
    private String registrationNumber;
    private String make;
    private String model;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer speed;
    private Integer heading;
    private String address;
    /** Time of the latest GPS fix. */
    private LocalDateTime gpsTime;
    /** Last time the device communicated with the server. */
    private LocalDateTime lastUpdate;
    private boolean online;
    private Boolean ignition;
    /** Fuel level (%) reported with the latest GPS record. */
    private BigDecimal fuelLevel;
    /** Fuel level (%) of the vehicle's first fuel sensor. */
    private BigDecimal sensorFuelLevel;
}
