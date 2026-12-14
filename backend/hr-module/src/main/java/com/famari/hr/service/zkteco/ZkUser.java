package com.famari.hr.service.zkteco;

/**
 * A user record on a device.
 *
 * @param uid       internal slot number (1..65535)
 * @param userId    enrolment number shown on the device (employees.biometric_id)
 * @param name      display name (24 bytes max on TFT devices, 8 on old B&W devices)
 * @param password  keypad password (8 characters max)
 * @param privilege 0 = user, 14 = administrator
 * @param groupId   access group ("" = default)
 * @param card      RFID card number (0 = none)
 */
public record ZkUser(int uid, String userId, String name, String password, int privilege, String groupId, long card) {
}
