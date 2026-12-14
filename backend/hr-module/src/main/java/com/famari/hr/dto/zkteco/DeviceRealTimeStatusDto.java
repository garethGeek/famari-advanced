package com.famari.hr.dto.zkteco;

import com.famari.hr.enums.zkteco.DeviceConnectionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** PHP ZktecoDevice::getRealTimeStatus. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceRealTimeStatusDto {

    private Long deviceId;
    private String deviceName;
    private DeviceConnectionStatus status;
    private String message;
    private Long responseTimeMs;
    private LocalDateTime lastCheck;
    /** Bootstrap color: success, warning, danger. */
    private String color;
}
