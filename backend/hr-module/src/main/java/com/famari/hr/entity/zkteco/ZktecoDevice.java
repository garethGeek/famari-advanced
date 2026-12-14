package com.famari.hr.entity.zkteco;

import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "zkteco_devices" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "zkteco_devices",
    indexes = {
        @Index(name = "zkteco_devices_device_id_index", columnList = "device_id"),
        @Index(name = "zkteco_devices_ip_address_index", columnList = "ip_address"),
        @Index(name = "zkteco_devices_is_active_index", columnList = "is_active")
    })
public class ZktecoDevice extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "device_id", nullable = false, unique = true, length = 255)
    private String deviceId;

    @Column(name = "serial_number", nullable = false, unique = true, length = 255)
    private String serialNumber;

    @Column(name = "ip_address", nullable = false, length = 255)
    private String ipAddress;

    @Column(name = "port", nullable = false)
    private Integer port = 4370;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "model", length = 255)
    private String model;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "last_sync_at")
    private LocalDateTime lastSyncAt;

    @Column(name = "last_sync")
    private LocalDateTime lastSync;

    @Column(name = "sync_settings", columnDefinition = "TEXT")
    private String syncSettings;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
