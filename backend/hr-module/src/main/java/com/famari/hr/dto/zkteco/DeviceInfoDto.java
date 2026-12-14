package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Information read from the device itself (PHP ZktecoService::getDeviceInfo, which only simulated it). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceInfoDto {

    private Long deviceId;
    private String deviceName;
    private String firmwareVersion;
    private String serialNumber;
    private String platform;
    private String deviceModelName;
    private String macAddress;
    private LocalDateTime deviceTime;
    private int userCount;
    private int userCapacity;
    private int fingerprintCount;
    private int fingerprintCapacity;
    private int recordCount;
    private int recordCapacity;
    private int cardCount;
    private int faceCount;
    /** True when the serial number on the device differs from the one saved in the system. */
    private boolean serialNumberMismatch;
}
