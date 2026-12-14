package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Result of writing employees to a device (PHP syncUsersToDevice / addEmployee). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSyncResultDto {

    private Long deviceId;
    private String deviceName;
    private boolean success;
    private int totalUsers;
    private int syncedCount;
    private int failedCount;
    /** First 10 problems (PHP limit). */
    private List<String> errors;
    private String message;
}
