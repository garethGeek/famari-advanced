package com.famari.hr.service.zkteco;

import com.famari.hr.dto.zkteco.ConnectionTestResultDto;
import com.famari.hr.dto.zkteco.DeviceHealthReportDto;
import com.famari.hr.dto.zkteco.DeviceInfoDto;
import com.famari.hr.dto.zkteco.DeviceOnlineStatusDto;
import com.famari.hr.dto.zkteco.DeviceRealTimeStatusDto;
import com.famari.hr.dto.zkteco.DeviceStatisticsDto;
import com.famari.hr.dto.zkteco.DeviceSyncStatusDto;

import java.util.List;

/** Read-only checks against the devices (connection, status, health, statistics). */
public interface ZktecoMonitorService {

    /** PHP testConnection. Never fails: an unreachable device gives success = false. */
    ConnectionTestResultDto testConnection(Long deviceId);

    /** PHP ZktecoDevice::getRealTimeStatus: online / partial / offline / error. */
    DeviceRealTimeStatusDto realTimeStatus(Long deviceId);

    /** Firmware, serial number, platform, clock and counters read from the device (502 when it cannot be read). */
    DeviceInfoDto info(Long deviceId);

    /** PHP getDeviceStatus: active devices and whether each answers. */
    List<DeviceOnlineStatusDto> onlineStatus();

    /** PHP getDeviceStatistics (all devices, checked in parallel). */
    DeviceStatisticsDto statistics();

    /** PHP getDeviceHealth: one device when deviceId is given, otherwise all devices. */
    DeviceHealthReportDto health(Long deviceId);

    /** PHP getAttendanceSyncStatus + getComprehensiveSyncStatus for the active devices. */
    List<DeviceSyncStatusDto> syncStatus();
}
