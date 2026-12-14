package com.famari.hr.serviceimpl.zkteco;

import com.famari.common.exception.ExternalServiceException;
import com.famari.hr.dto.zkteco.ConnectionTestResultDto;
import com.famari.hr.dto.zkteco.DeviceHealthDto;
import com.famari.hr.dto.zkteco.DeviceHealthReportDto;
import com.famari.hr.dto.zkteco.DeviceInfoDto;
import com.famari.hr.dto.zkteco.DeviceOnlineStatusDto;
import com.famari.hr.dto.zkteco.DeviceRealTimeStatusDto;
import com.famari.hr.dto.zkteco.DeviceStatisticsDto;
import com.famari.hr.dto.zkteco.DeviceSyncStatusDto;
import com.famari.hr.entity.zkteco.ZktecoDevice;
import com.famari.hr.enums.zkteco.DeviceConnectionStatus;
import com.famari.hr.service.zkteco.ZkConnectionException;
import com.famari.hr.service.zkteco.ZkDeviceSizes;
import com.famari.hr.service.zkteco.ZkProbeResult;
import com.famari.hr.service.zkteco.ZktecoClient;
import com.famari.hr.service.zkteco.ZktecoMonitorService;
import com.famari.hr.service.zkteco.ZktecoSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

/**
 * Status checks. A "probe" opens a TCP connection to the device port and performs the ZK handshake
 * (PHP pinged the host with ICMP and then opened a socket). Several devices are probed in parallel.
 * No transaction is held while devices answer.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class ZktecoMonitorServiceImpl implements ZktecoMonitorService {

    private final ZktecoClient client;
    private final ZktecoSyncStore store;

    @Override
    public ConnectionTestResultDto testConnection(Long deviceId) {
        ZktecoDevice device = store.device(deviceId);
        ZkProbeResult probe = client.probe(device.getIpAddress(), device.getPort());
        Long elapsed = probe.tcpConnectMs() == null ? null
                : probe.tcpConnectMs() + (probe.handshakeMs() == null ? 0 : probe.handshakeMs());
        String message;
        if (probe.connected()) {
            message = "Connection successful" + (probe.firmwareVersion() != null ? " (firmware " + probe.firmwareVersion() + ")" : "");
        } else if (probe.reachable()) {
            message = "The device port is open but the device did not accept the connection: " + probe.error();
        } else {
            message = "Connection failed: " + probe.error();
        }
        return ConnectionTestResultDto.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .success(probe.connected())
                .message(message)
                .responseTimeMs(elapsed)
                .firmwareVersion(probe.firmwareVersion())
                .build();
    }

    @Override
    public DeviceRealTimeStatusDto realTimeStatus(Long deviceId) {
        ZktecoDevice device = store.device(deviceId);
        DeviceRealTimeStatusDto.DeviceRealTimeStatusDtoBuilder status = DeviceRealTimeStatusDto.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .lastCheck(LocalDateTime.now());
        try {
            ZkProbeResult probe = client.probe(device.getIpAddress(), device.getPort());
            if (!probe.reachable()) {
                return status.status(DeviceConnectionStatus.OFFLINE).message("Device is not reachable")
                        .responseTimeMs(null).color("danger").build();
            }
            if (probe.connected()) {
                return status.status(DeviceConnectionStatus.ONLINE).message("Device is online and responding")
                        .responseTimeMs(probe.tcpConnectMs()).color("success").build();
            }
            return status.status(DeviceConnectionStatus.PARTIAL)
                    .message("Device is reachable but the ZKTeco service is unavailable" + (probe.error() != null ? ": " + probe.error() : ""))
                    .responseTimeMs(probe.tcpConnectMs()).color("warning").build();
        } catch (RuntimeException ex) {
            log.warn("ZKTeco status check of {} failed", device.getName(), ex);
            return status.status(DeviceConnectionStatus.ERROR).message("Connection error: " + ex.getMessage())
                    .color("danger").build();
        }
    }

    @Override
    public DeviceInfoDto info(Long deviceId) {
        ZktecoDevice device = store.device(deviceId);
        try (ZktecoSession session = client.open(device.getIpAddress(), device.getPort())) {
            ZkDeviceSizes sizes = session.readSizes();
            String firmware = optional(session::getFirmwareVersion);
            String serial = optional(session::getSerialNumber);
            return DeviceInfoDto.builder()
                    .deviceId(device.getId())
                    .deviceName(device.getName())
                    .firmwareVersion(firmware)
                    .serialNumber(serial)
                    .platform(optional(session::getPlatform))
                    .deviceModelName(optional(session::getDeviceName))
                    .macAddress(optional(session::getMacAddress))
                    .deviceTime(optional(session::getDeviceTime))
                    .userCount(sizes.users())
                    .userCapacity(sizes.usersCapacity())
                    .fingerprintCount(sizes.fingers())
                    .fingerprintCapacity(sizes.fingersCapacity())
                    .recordCount(sizes.records())
                    .recordCapacity(sizes.recordsCapacity())
                    .cardCount(sizes.cards())
                    .faceCount(sizes.faces())
                    .serialNumberMismatch(serial != null && !serial.isBlank()
                            && !serial.trim().equalsIgnoreCase(device.getSerialNumber()))
                    .build();
        }
    }

    @Override
    public List<DeviceOnlineStatusDto> onlineStatus() {
        List<ZktecoDevice> devices = store.activeDevices();
        List<ZkProbeResult> probes = probeAll(devices);
        List<DeviceOnlineStatusDto> rows = new ArrayList<>(devices.size());
        for (int i = 0; i < devices.size(); i++) {
            ZktecoDevice d = devices.get(i);
            rows.add(DeviceOnlineStatusDto.builder()
                    .id(d.getId())
                    .name(d.getName())
                    .ipAddress(d.getIpAddress())
                    .port(d.getPort())
                    .online(probes.get(i).connected())
                    .lastSyncAt(d.getLastSyncAt())
                    .active(Boolean.TRUE.equals(d.getIsActive()))
                    .build());
        }
        return rows;
    }

    @Override
    public DeviceStatisticsDto statistics() {
        List<ZktecoDevice> devices = store.allDevices();
        List<DeviceHealthDto> health = healthOf(devices);
        int online = (int) health.stream().filter(DeviceHealthDto::isOnline).count();
        int users = health.stream().filter(DeviceHealthDto::isOnline)
                .map(DeviceHealthDto::getUserCount).filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
        List<Long> times = health.stream().map(DeviceHealthDto::getResponseTimeMs).filter(Objects::nonNull).toList();
        return DeviceStatisticsDto.builder()
                .totalDevices(devices.size())
                .enabledDevices(store.enabledDeviceCount())
                .onlineDevices(online)
                .offlineDevices(devices.size() - online)
                .totalUsers(users)
                .onlinePercentage(devices.isEmpty() ? 0 : round1(online * 100.0 / devices.size()))
                .averageUsersPerDevice(online == 0 ? 0 : round1((double) users / online))
                .averageResponseTimeMs(times.isEmpty() ? null : round2(times.stream().mapToLong(Long::longValue).average().orElse(0)))
                .maxResponseTimeMs(times.stream().max(Long::compare).orElse(null))
                .minResponseTimeMs(times.stream().min(Long::compare).orElse(null))
                .deviceDetails(health)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    @Override
    public DeviceHealthReportDto health(Long deviceId) {
        List<ZktecoDevice> devices = deviceId != null ? List.of(store.device(deviceId)) : store.allDevices();
        List<DeviceHealthDto> health = healthOf(devices);
        int online = (int) health.stream().filter(DeviceHealthDto::isOnline).count();
        List<Long> times = health.stream().map(DeviceHealthDto::getResponseTimeMs).filter(Objects::nonNull).toList();
        return DeviceHealthReportDto.builder()
                .devices(health)
                .totalChecked(health.size())
                .online(online)
                .offline(health.size() - online)
                .averageResponseTimeMs(times.isEmpty() ? null : round2(times.stream().mapToLong(Long::longValue).average().orElse(0)))
                .healthScore(health.isEmpty() ? 0 : (int) Math.round(online * 100.0 / health.size()))
                .build();
    }

    @Override
    public List<DeviceSyncStatusDto> syncStatus() {
        List<ZktecoDevice> devices = store.activeDevices();
        List<ZkProbeResult> probes = probeAll(devices);
        long usersInSystem = store.employeesWithCredentials();
        List<DeviceSyncStatusDto> rows = new ArrayList<>(devices.size());
        for (int i = 0; i < devices.size(); i++) {
            ZktecoDevice d = devices.get(i);
            ZkProbeResult p = probes.get(i);
            Integer onDevice = p.connected() && p.sizes() != null ? p.sizes().users() : null;
            rows.add(DeviceSyncStatusDto.builder()
                    .deviceId(d.getId())
                    .deviceName(d.getName())
                    .online(p.connected())
                    .usersOnDevice(onDevice)
                    .usersInSystem(usersInSystem)
                    .syncNeeded(onDevice != null && onDevice != usersInSystem)
                    .todayRecords(store.todayRecords(d.getDeviceId()))
                    .lastSyncAt(d.getLastSyncAt())
                    .error(p.error())
                    .build());
        }
        return rows;
    }

    // ------------------------------------------------------------------ helpers

    private List<DeviceHealthDto> healthOf(List<ZktecoDevice> devices) {
        List<ZkProbeResult> probes = probeAll(devices);
        LocalDateTime now = LocalDateTime.now();
        List<DeviceHealthDto> rows = new ArrayList<>(devices.size());
        for (int i = 0; i < devices.size(); i++) {
            ZktecoDevice d = devices.get(i);
            ZkProbeResult p = probes.get(i);
            List<String> errors = new ArrayList<>();
            if (p.error() != null) {
                errors.add(p.error());
            }
            rows.add(DeviceHealthDto.builder()
                    .deviceId(d.getId())
                    .deviceName(d.getName())
                    .ipAddress(d.getIpAddress())
                    .port(d.getPort())
                    .active(Boolean.TRUE.equals(d.getIsActive()))
                    .reachable(p.reachable())
                    .canConnect(p.connected())
                    .online(p.connected())
                    .status(p.connected() ? "ONLINE" : "OFFLINE")
                    .responseTimeMs(p.tcpConnectMs())
                    .connectionTimeMs(p.handshakeMs())
                    .commandTest(p.connected() ? (p.firmwareVersion() != null ? "PASSED" : "FAILED") : null)
                    .firmwareVersion(p.firmwareVersion())
                    .userCount(p.sizes() != null ? p.sizes().users() : null)
                    .recordCount(p.sizes() != null ? p.sizes().records() : null)
                    .lastCheck(now)
                    .errors(errors)
                    .build());
        }
        return rows;
    }

    /** Probes the devices in parallel (one virtual thread each), results in the same order. */
    private List<ZkProbeResult> probeAll(List<ZktecoDevice> devices) {
        if (devices.isEmpty()) {
            return List.of();
        }
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<ZkProbeResult>> futures = devices.stream()
                    .map(d -> executor.submit(() -> client.probe(d.getIpAddress(), d.getPort())))
                    .toList();
            List<ZkProbeResult> results = new ArrayList<>(futures.size());
            for (Future<ZkProbeResult> f : futures) {
                results.add(await(f));
            }
            return results;
        }
    }

    private static ZkProbeResult await(Future<ZkProbeResult> future) {
        try {
            return future.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new ZkProbeResult(false, null, false, null, null, null, "Status check interrupted");
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            return new ZkProbeResult(false, null, false, null, null, null, cause.getMessage());
        }
    }

    /** Value of an optional device command; null when the device does not support it (connection errors still fail). */
    private static <T> T optional(Supplier<T> read) {
        try {
            return read.get();
        } catch (ZkConnectionException ex) {
            throw ex;
        } catch (ExternalServiceException ex) {
            log.debug("ZKTeco optional value not available: {}", ex.getMessage());
            return null;
        }
    }

    private static double round1(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
