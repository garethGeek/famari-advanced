package com.famari.tracking.entity.fuelsensor;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "fuel_sensors" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fuel_sensors",
    indexes = {
        @Index(name = "fuel_sensors_vehicle_id_status_index", columnList = "vehicle_id, status"),
        @Index(name = "fuel_sensors_sensor_id_index", columnList = "sensor_id"),
        @Index(name = "fuel_sensors_tracking_device_id_index", columnList = "tracking_device_id")
    })
public class FuelSensor extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tracking_device_id")
    private TrackingDevice trackingDevice;

    @Column(name = "sensor_id", nullable = false, unique = true, length = 255)
    private String sensorId;

    @Column(name = "sensor_type", nullable = false, length = 255)
    private String sensorType = "analog";

    @Column(name = "input_number")
    private Integer inputNumber;

    @Column(name = "tank_capacity", nullable = false, precision = 8, scale = 2)
    private BigDecimal tankCapacity;

    @Column(name = "min_voltage", nullable = false, precision = 5, scale = 3)
    private BigDecimal minVoltage = new BigDecimal("0.000");

    @Column(name = "max_voltage", nullable = false, precision = 5, scale = 3)
    private BigDecimal maxVoltage = new BigDecimal("5.000");

    @Column(name = "calibration_table", columnDefinition = "TEXT")
    private String calibrationTable;

    @Column(name = "current_level", precision = 5, scale = 2)
    private BigDecimal currentLevel;

    @Column(name = "current_liters", precision = 8, scale = 2)
    private BigDecimal currentLiters;

    @Column(name = "last_reading")
    private LocalDateTime lastReading;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private FuelSensorStatus status = FuelSensorStatus.ACTIVE;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
