package com.famari.hr.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * ZKTeco device communication settings (app.zkteco.*). All have safe defaults, so nothing has
 * to be added to application.yml unless a value must change.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.zkteco")
public class ZktecoProperties {

    /** TCP connect timeout to a device (ms). */
    private int connectTimeoutMs = 5000;

    /** Socket read timeout for each device reply (ms). */
    private int readTimeoutMs = 10000;

    /**
     * Communication key (COMM password) set on the devices; 0 = none (factory default).
     * Only used when a device answers CMD_CONNECT with "unauthorized".
     */
    private long commKey = 0;

    /** How long an operation waits for another operation on the same device to finish (ms). */
    private int deviceLockWaitMs = 60000;

    /**
     * Cron of the automatic attendance pull from all active devices. "-" (default) = disabled:
     * the PHP system had no scheduler, sync was manual. Example: "0 *&#47;15 * * * *" every 15 minutes.
     */
    private String syncCron = "-";

    /** Days back from today that a sync imports when no date range is given (PHP default 30). */
    private int syncDefaultDays = 30;
}
