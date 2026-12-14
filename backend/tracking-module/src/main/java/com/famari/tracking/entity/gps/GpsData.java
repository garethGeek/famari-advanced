package com.famari.tracking.entity.gps;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.tracking.entity.device.TrackingDevice;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "gps_data" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "gps_data",
    indexes = {
        @Index(name = "gps_data_tracking_device_id_gps_time_index", columnList = "tracking_device_id, gps_time"),
        @Index(name = "gps_data_vehicle_id_gps_time_index", columnList = "vehicle_id, gps_time"),
        @Index(name = "gps_data_gps_time_index", columnList = "gps_time"),
        @Index(name = "gps_data_latitude_longitude_index", columnList = "latitude, longitude")
    })
public class GpsData extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tracking_device_id", nullable = false)
    private TrackingDevice trackingDevice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "speed", nullable = false)
    private Integer speed = 0;

    @Column(name = "heading")
    private Integer heading;

    @Column(name = "altitude")
    private Integer altitude;

    @Column(name = "satellites")
    private Integer satellites;

    @Column(name = "hdop", precision = 5, scale = 2)
    private BigDecimal hdop;

    @Column(name = "valid_fix", nullable = false)
    private Boolean validFix = true;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "gps_time", nullable = false)
    private LocalDateTime gpsTime = LocalDateTime.now();

    @Column(name = "raw_data", columnDefinition = "TEXT")
    private String rawData;

    @Column(name = "odometer", precision = 10, scale = 2)
    private BigDecimal odometer;

    @Column(name = "fuel_level", precision = 5, scale = 2)
    private BigDecimal fuelLevel;

    @Column(name = "fuel_consumed", precision = 8, scale = 2)
    private BigDecimal fuelConsumed;

    @Column(name = "engine_hours")
    private Integer engineHours;

    @Column(name = "ignition")
    private Boolean ignition;

    @Column(name = "io_data", columnDefinition = "TEXT")
    private String ioData;
}
