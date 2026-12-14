package com.famari.tracking.serviceimpl.device;

import com.famari.tracking.mapper.device.TrackingDeviceMapper;
import com.famari.tracking.repository.device.TrackingDeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sets tracking_devices.is_online back to false for devices that stopped communicating.
 * The API always computes "online" from last_communication (PHP accessor); this keeps the stored
 * column consistent for anything that reads it directly (reports, other modules).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TrackingDeviceStatusJob {

    private final TrackingDeviceRepository deviceRepository;
    private final TrackingDeviceMapper deviceMapper;

    @Transactional
    @Scheduled(fixedDelayString = "${app.tracking.offline-sweep-ms:60000}", initialDelayString = "${app.tracking.offline-sweep-ms:60000}")
    public void markSilentDevicesOffline() {
        int changed = deviceRepository.markOfflineBefore(deviceMapper.onlineCutoff());
        if (changed > 0) {
            log.debug("{} tracking device(s) marked offline", changed);
        }
    }
}
