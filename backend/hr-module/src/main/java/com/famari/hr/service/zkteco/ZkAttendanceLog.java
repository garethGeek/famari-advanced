package com.famari.hr.service.zkteco;

import java.time.LocalDateTime;

/**
 * One attendance punch read from a device.
 *
 * @param userId    enrolment number of the user (employees.biometric_id)
 * @param uid       internal slot number of the user
 * @param timestamp punch time (device local time)
 * @param verifyType verification method code (fingerprint, card, password...)
 * @param punch     punch state: 0 check-in, 1 check-out, 2 break-out, 3 break-in, 4 OT-in, 5 OT-out, 255 undefined
 */
public record ZkAttendanceLog(String userId, int uid, LocalDateTime timestamp, int verifyType, int punch) {
}
