package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Result of clearing the attendance log stored on a device. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceLogClearResultDto {

    private Long deviceId;
    private String deviceName;
    /** Log records on the device before clearing. */
    private int clearedRecords;
    private String message;
}
