package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A user record stored on a ZKTeco device. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceUserDto {

    /** Internal slot number on the device. */
    private int uid;
    /** Enrolment number shown on the device (employees.biometric_id). */
    private String userId;
    private String name;
    private Long cardNumber;
    private int privilege;
}
