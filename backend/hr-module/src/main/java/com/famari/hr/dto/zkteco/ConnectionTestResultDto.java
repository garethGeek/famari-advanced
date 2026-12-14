package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** PHP ZktecoController::testConnection. A failed test is a normal result (success=false), not an error. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionTestResultDto {

    private Long deviceId;
    private String deviceName;
    private boolean success;
    private String message;
    private Long responseTimeMs;
    private String firmwareVersion;
}
