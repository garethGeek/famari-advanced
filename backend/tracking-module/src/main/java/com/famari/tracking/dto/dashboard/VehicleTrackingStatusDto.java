package com.famari.tracking.dto.dashboard;

import com.famari.tracking.enums.device.TrackingDeviceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One row of the dashboard's "Vehicle Status" table: a vehicle, its tracking device and fuel level.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleTrackingStatusDto {

    private Long vehicleId;
    private String make;
    private String model;
    private Integer year;
    private String registrationNumber;
    /** Null when the vehicle has no tracking device. */
    private Long trackingDeviceId;
    private String deviceId;
    private String deviceType;
    private TrackingDeviceStatus deviceStatus;
    private boolean online;
    private LocalDateTime lastCommunication;
    private String lastAddress;
    private BigDecimal lastLatitude;
    private BigDecimal lastLongitude;
    private Integer lastSpeed;
    private boolean hasFuelSensor;
    /** Fuel level in percent from the vehicle's first fuel sensor (null when unknown). */
    private BigDecimal fuelLevel;
}
