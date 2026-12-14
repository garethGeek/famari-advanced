package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** PHP ZktecoController::getDeviceStatus (one row per active device). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceOnlineStatusDto {

    private Long id;
    private String name;
    private String ipAddress;
    private Integer port;
    private boolean online;
    private LocalDateTime lastSyncAt;
    private Boolean active;
}
