package com.famari.tracking.entity.vehicletrip;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "vehicle_trips" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "vehicle_trips",
    indexes = {
        @Index(name = "vehicle_trips_tracking_device_id_foreign", columnList = "tracking_device_id"),
        @Index(name = "vehicle_trips_vehicle_id_start_time_index", columnList = "vehicle_id, start_time"),
        @Index(name = "vehicle_trips_driver_id_start_time_index", columnList = "driver_id, start_time"),
        @Index(name = "vehicle_trips_start_time_index", columnList = "start_time"),
        @Index(name = "vehicle_trips_status_index", columnList = "status")
    })
public class VehicleTrip extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tracking_device_id")
    private TrackingDevice trackingDevice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Employee driver;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime = LocalDateTime.now();

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "start_latitude", precision = 10, scale = 8)
    private BigDecimal startLatitude;

    @Column(name = "start_longitude", precision = 11, scale = 8)
    private BigDecimal startLongitude;

    @Column(name = "start_address", length = 255)
    private String startAddress;

    @Column(name = "end_latitude", precision = 10, scale = 8)
    private BigDecimal endLatitude;

    @Column(name = "end_longitude", precision = 11, scale = 8)
    private BigDecimal endLongitude;

    @Column(name = "end_address", length = 255)
    private String endAddress;

    @Column(name = "distance_km", nullable = false, precision = 10, scale = 2)
    private BigDecimal distanceKm = new BigDecimal("0.00");

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 0;

    @Column(name = "max_speed", nullable = false)
    private Integer maxSpeed = 0;

    @Column(name = "avg_speed", nullable = false)
    private Integer avgSpeed = 0;

    @Column(name = "fuel_start", precision = 8, scale = 2)
    private BigDecimal fuelStart;

    @Column(name = "fuel_end", precision = 8, scale = 2)
    private BigDecimal fuelEnd;

    @Column(name = "fuel_consumed", precision = 8, scale = 2)
    private BigDecimal fuelConsumed;

    @Column(name = "fuel_efficiency", precision = 5, scale = 2)
    private BigDecimal fuelEfficiency;

    @Column(name = "idle_time_minutes", nullable = false)
    private Integer idleTimeMinutes = 0;

    @Column(name = "engine_hours", nullable = false)
    private Integer engineHours = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private VehicleTripStatus status = VehicleTripStatus.ONGOING;

    @Column(name = "route_points", columnDefinition = "TEXT")
    private String routePoints;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
