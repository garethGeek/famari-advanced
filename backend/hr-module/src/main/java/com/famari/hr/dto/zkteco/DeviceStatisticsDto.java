package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** PHP ZktecoController::getDeviceStatistics. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceStatisticsDto {

    private int totalDevices;
    private long enabledDevices;
    private int onlineDevices;
    private int offlineDevices;
    /** Users stored on all online devices. */
    private int totalUsers;
    private double onlinePercentage;
    private double averageUsersPerDevice;
    private Double averageResponseTimeMs;
    private Long maxResponseTimeMs;
    private Long minResponseTimeMs;
    private List<DeviceHealthDto> deviceDetails;
    private LocalDateTime lastUpdated;
}
