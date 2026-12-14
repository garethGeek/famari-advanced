package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** PHP ZktecoService::checkDeviceHealth, plus the user count read from the device. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceHealthDto {

    private Long deviceId;
    private String deviceName;
    private String ipAddress;
    private Integer port;
    private Boolean active;
    /** TCP port reachable. */
    private boolean reachable;
    /** ZK protocol handshake succeeded. */
    private boolean canConnect;
    private boolean online;
    /** ONLINE or OFFLINE. */
    private String status;
    /** Time to open the TCP connection (ms). */
    private Long responseTimeMs;
    /** Time of the protocol handshake (ms). */
    private Long connectionTimeMs;
    /** PASSED / FAILED (firmware version command), empty when not connected. */
    private String commandTest;
    private String firmwareVersion;
    private Integer userCount;
    private Integer recordCount;
    private LocalDateTime lastCheck;
    private List<String> errors;
}
