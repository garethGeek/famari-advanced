package com.famari.tracking.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * One row of the dashboard's "Online Devices" panel.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineDeviceDto {

    private Long id;
    private String deviceId;
    private String deviceType;
    private Long vehicleId;
    private String vehicleRegistrationNumber;
    private LocalDateTime lastCommunication;
    private Integer lastSpeed;
    private String lastAddress;
}
