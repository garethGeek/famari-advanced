package com.famari.hr.scheduler;

import com.famari.hr.dto.zkteco.BulkAttendanceSyncResultDto;
import com.famari.hr.service.zkteco.ZktecoSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Automatic attendance pull from all active ZKTeco devices. Disabled unless app.zkteco.sync-cron
 * is set (the PHP system had no scheduler; sync was started by hand).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ZktecoAttendanceSyncJob {

    private final ZktecoSyncService syncService;
    private final AtomicBoolean running = new AtomicBoolean(false);

    @Scheduled(cron = "${app.zkteco.sync-cron:-}")
    public void syncAllDevices() {
        if (!running.compareAndSet(false, true)) {
            log.info("ZKTeco scheduled sync skipped: the previous run is still busy");
            return;
        }
        try {
            BulkAttendanceSyncResultDto result = syncService.syncAll();
            log.info("ZKTeco scheduled sync: {}", result.getMessage());
        } catch (RuntimeException ex) {
            log.error("ZKTeco scheduled sync failed", ex);
        } finally {
            running.set(false);
        }
    }
}
