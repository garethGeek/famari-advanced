package com.famari.tracking.dto.device;

import com.famari.tracking.enums.device.TrackingDeviceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A GPS tracking device with its vehicle and last reported position.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingDeviceResponseDto {

    private Long id;
    private String deviceId;
    private String deviceType;
    private String deviceModel;
    private String simCardNumber;
    private String phoneNumber;
    private Long vehicleId;
    private String vehicleRegistrationNumber;
    /** "Make Model". */
    private String vehicleName;
    private TrackingDeviceStatus status;
    /** Device settings (JSON text). */
    private String configuration;
    private LocalDateTime lastCommunication;
    private BigDecimal lastLatitude;
    private BigDecimal lastLongitude;
    private Integer lastSpeed;
    private String lastAddress;
    /** Communicated within the online window (10 minutes). */
    private boolean online;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
