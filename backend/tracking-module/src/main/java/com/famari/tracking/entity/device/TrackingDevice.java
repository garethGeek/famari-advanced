package com.famari.tracking.entity.device;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.tracking.enums.device.TrackingDeviceStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "tracking_devices" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tracking_devices",
    indexes = {
        @Index(name = "tracking_devices_device_id_device_type_index", columnList = "device_id, device_type"),
        @Index(name = "tracking_devices_vehicle_id_index", columnList = "vehicle_id"),
        @Index(name = "tracking_devices_status_index", columnList = "status")
    })
public class TrackingDevice extends BaseEntity {

    @Column(name = "device_id", nullable = false, unique = true, length = 255)
    private String deviceId;

    @Column(name = "device_type", nullable = false, length = 255)
    private String deviceType = "teltonika";

    @Column(name = "device_model", length = 255)
    private String deviceModel;

    @Column(name = "sim_card_number", length = 255)
    private String simCardNumber;

    @Column(name = "phone_number", length = 255)
    private String phoneNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private TrackingDeviceStatus status = TrackingDeviceStatus.ACTIVE;

    @Column(name = "configuration", columnDefinition = "TEXT")
    private String configuration;

    @Column(name = "last_communication")
    private LocalDateTime lastCommunication;

    @Column(name = "last_latitude", precision = 10, scale = 8)
    private BigDecimal lastLatitude;

    @Column(name = "last_longitude", precision = 11, scale = 8)
    private BigDecimal lastLongitude;

    @Column(name = "last_speed")
    private Integer lastSpeed;

    @Column(name = "last_address", length = 255)
    private String lastAddress;

    @Column(name = "is_online", nullable = false)
    private Boolean isOnline = false;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
