package com.famari.hr.service.zkteco;

import com.famari.hr.dto.zkteco.AttendanceSyncRequestDto;
import com.famari.hr.dto.zkteco.AttendanceSyncResultDto;
import com.famari.hr.dto.zkteco.BiometricCredentialsDto;
import com.famari.hr.dto.zkteco.BulkAttendanceSyncResultDto;
import com.famari.hr.dto.zkteco.DeviceLogClearResultDto;
import com.famari.hr.dto.zkteco.SyncEmployeesDto;
import com.famari.hr.dto.zkteco.UserImportResultDto;
import com.famari.hr.dto.zkteco.UserSyncResultDto;

/**
 * Data exchange with the devices (PHP ZktecoController sync / users / clear actions).
 * Device failures raise ExternalServiceException (HTTP 502).
 */
public interface ZktecoSyncService {

    /** Pulls punches in the date range (default: last app.zkteco.sync-default-days days) into attendance. */
    AttendanceSyncResultDto syncAttendance(Long deviceId, AttendanceSyncRequestDto request);

    /** syncAttendance for every active device; a failing device does not stop the others. */
    BulkAttendanceSyncResultDto syncAll();

    /** Deletes the punch log stored on the device. Attendance already imported is kept. */
    DeviceLogClearResultDto clearDeviceLog(Long deviceId);

    /** Writes one employee to the device as a user (credentials generated when missing). */
    UserSyncResultDto addEmployee(Long deviceId, Long employeeId);

    /** Writes every active employee to the device. */
    UserSyncResultDto syncUsers(Long deviceId);

    /** Reads the device users and copies card number / password to the matching employees. */
    UserImportResultDto importUsers(Long deviceId);

    /** Employees and their credential state for the "Manage Users" dialog (PHP showEmployeesForSync). */
    SyncEmployeesDto employeesForSync(Long deviceId);

    BiometricCredentialsDto generateCredentials(Long employeeId);
}
