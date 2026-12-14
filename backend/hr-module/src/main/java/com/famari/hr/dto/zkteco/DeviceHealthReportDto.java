package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** PHP ZktecoController::getDeviceHealth (all devices + summary). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceHealthReportDto {

    private List<DeviceHealthDto> devices;
    private int totalChecked;
    private int online;
    private int offline;
    private Double averageResponseTimeMs;
    /** online / checked * 100. */
    private int healthScore;
}
