package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** PHP getComprehensiveSyncStatus + getAttendanceSyncStatus, per active device. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceSyncStatusDto {

    private Long deviceId;
    private String deviceName;
    private boolean online;
    /** Users stored on the device (null when offline). */
    private Integer usersOnDevice;
    /** Active employees with biometric ID and card number. */
    private long usersInSystem;
    /** Online and the two counts differ. */
    private boolean syncNeeded;
    private long todayRecords;
    private LocalDateTime lastSyncAt;
    private String error;
}
