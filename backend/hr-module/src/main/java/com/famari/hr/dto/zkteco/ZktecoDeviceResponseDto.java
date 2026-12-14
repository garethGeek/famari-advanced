package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZktecoDeviceResponseDto {

    private Long id;
    private String name;
    private String deviceId;
    private String serialNumber;
    private String ipAddress;
    private Integer port;
    private String location;
    private String model;
    private Boolean isActive;
    /** Last attendance/user sync of any kind. */
    private LocalDateTime lastSyncAt;
    /** Last successful attendance pull. */
    private LocalDateTime lastSync;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
