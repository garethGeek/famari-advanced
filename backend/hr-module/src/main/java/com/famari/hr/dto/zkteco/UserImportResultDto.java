package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Result of reading the users of a device into the system (PHP importUsersFromDevice). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserImportResultDto {

    private Long deviceId;
    private String deviceName;
    private int totalDeviceUsers;
    /** Employees (matched by biometric ID) whose card number / device password were updated from the device. */
    private int updatedUsers;
    /** Device users that match no employee; create the employee and give it this biometric ID to link it. */
    private List<DeviceUserDto> unmatchedUsers;
    private List<String> errors;
    private String message;
}
