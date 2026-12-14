package com.famari.hr.controller.zkteco;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.hr.dto.attendance.AttendanceResponseDto;
import com.famari.hr.dto.zkteco.AddEmployeeRequestDto;
import com.famari.hr.dto.zkteco.AttendanceSyncRequestDto;
import com.famari.hr.dto.zkteco.AttendanceSyncResultDto;
import com.famari.hr.dto.zkteco.BiometricCredentialsDto;
import com.famari.hr.dto.zkteco.BulkAttendanceSyncResultDto;
import com.famari.hr.dto.zkteco.ConnectionTestResultDto;
import com.famari.hr.dto.zkteco.DeviceHealthReportDto;
import com.famari.hr.dto.zkteco.DeviceInfoDto;
import com.famari.hr.dto.zkteco.DeviceLogClearResultDto;
import com.famari.hr.dto.zkteco.DeviceOnlineStatusDto;
import com.famari.hr.dto.zkteco.DeviceRealTimeStatusDto;
import com.famari.hr.dto.zkteco.DeviceStatisticsDto;
import com.famari.hr.dto.zkteco.DeviceSyncStatusDto;
import com.famari.hr.dto.zkteco.SyncEmployeesDto;
import com.famari.hr.dto.zkteco.UserImportResultDto;
import com.famari.hr.dto.zkteco.UserSyncResultDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceDetailDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceRequestDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceResponseDto;
import com.famari.hr.service.zkteco.ZktecoDeviceService;
import com.famari.hr.service.zkteco.ZktecoMonitorService;
import com.famari.hr.service.zkteco.ZktecoSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * ZKTeco biometric devices (PHP ZktecoController, routes hr.zkteco.* and settings.zkteco.*).
 * Device communication errors answer 502.
 * Permissions: reading = hr.view, data exchange = hr.edit, device configuration and clearing the
 * device log = settings.edit.
 */
@Tag(name = "HR - ZKTeco devices")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/hr/zkteco-devices")
public class ZktecoDeviceController {

    private final ZktecoDeviceService deviceService;
    private final ZktecoMonitorService monitorService;
    private final ZktecoSyncService syncService;

    // ------------------------------------------------------------------ device records

    @Operation(summary = "All devices, newest first")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping
    public ListResponse<ZktecoDeviceResponseDto> list() {
        return ListResponse.success(deviceService.list());
    }

    @Operation(summary = "One device")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}")
    public Response<ZktecoDeviceResponseDto> get(@PathVariable Long id) {
        return Response.success(deviceService.getById(id));
    }

    @Operation(summary = "Device with attendance counters and the 20 latest attendance records")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}/detail")
    public Response<ZktecoDeviceDetailDto> detail(@PathVariable Long id) {
        return Response.success(deviceService.detail(id));
    }

    @Operation(summary = "Attendance records pulled from the device (50 per page)")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}/attendance")
    public PageResponse<AttendanceResponseDto> attendance(
            @PathVariable Long id,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "50") int size) {
        return PageResponse.success(deviceService.attendance(id, page, size));
    }

    @Operation(summary = "Add a device (device ID generated when empty)")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<ZktecoDeviceResponseDto> create(@Valid @RequestBody ZktecoDeviceRequestDto request) {
        return Response.success(deviceService.create(request), "ZKTeco device added successfully.");
    }

    @Operation(summary = "Update a device")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PutMapping("/{id}")
    public Response<ZktecoDeviceResponseDto> update(@PathVariable Long id, @Valid @RequestBody ZktecoDeviceRequestDto request) {
        return Response.success(deviceService.update(id, request), "Device updated successfully.");
    }

    @Operation(summary = "Delete a device and the attendance records it produced")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return Response.success("Device and all associated data deleted successfully.");
    }

    @Operation(summary = "Enable / disable a device")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PostMapping("/{id}/toggle-status")
    public Response<ZktecoDeviceResponseDto> toggleStatus(@PathVariable Long id) {
        ZktecoDeviceResponseDto device = deviceService.toggleStatus(id);
        return Response.success(device, "Device has been " + (Boolean.TRUE.equals(device.getIsActive()) ? "enabled" : "disabled") + " successfully.");
    }

    // ------------------------------------------------------------------ status

    @Operation(summary = "Test the connection (success = false when the device does not answer)")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @PostMapping("/{id}/test-connection")
    public Response<ConnectionTestResultDto> testConnection(@PathVariable Long id) {
        return Response.success(monitorService.testConnection(id));
    }

    @Operation(summary = "Live status: online, partial, offline or error")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}/real-time-status")
    public Response<DeviceRealTimeStatusDto> realTimeStatus(@PathVariable Long id) {
        return Response.success(monitorService.realTimeStatus(id));
    }

    @Operation(summary = "Information read from the device: firmware, serial number, clock, counters")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}/info")
    public Response<DeviceInfoDto> info(@PathVariable Long id) {
        return Response.success(monitorService.info(id));
    }

    @Operation(summary = "Active devices and whether each answers")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/status")
    public ListResponse<DeviceOnlineStatusDto> status() {
        return ListResponse.success(monitorService.onlineStatus());
    }

    @Operation(summary = "Device statistics (all devices are checked)")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/statistics")
    public Response<DeviceStatisticsDto> statistics() {
        return Response.success(monitorService.statistics());
    }

    @Operation(summary = "Health check of one device (deviceId) or all devices")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/health")
    public Response<DeviceHealthReportDto> health(@RequestParam(required = false) Long deviceId) {
        return Response.success(monitorService.health(deviceId));
    }

    @Operation(summary = "Sync status of the active devices: users on device vs. in the system, today's records")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/sync-status")
    public ListResponse<DeviceSyncStatusDto> syncStatus() {
        return ListResponse.success(monitorService.syncStatus());
    }

    // ------------------------------------------------------------------ attendance

    @Operation(summary = "Pull attendance from the device (default range: the last 30 days)")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PostMapping({"/{id}/sync-attendance", "/{id}/sync"})
    public Response<AttendanceSyncResultDto> syncAttendance(@PathVariable Long id,
                                                            @Valid @RequestBody(required = false) AttendanceSyncRequestDto request) {
        AttendanceSyncResultDto result = syncService.syncAttendance(id, request);
        return Response.success(result, result.getMessage());
    }

    @Operation(summary = "Pull attendance from every active device")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PostMapping("/sync-all")
    public Response<BulkAttendanceSyncResultDto> syncAll() {
        BulkAttendanceSyncResultDto result = syncService.syncAll();
        return Response.success(result, result.getMessage());
    }

    @Operation(summary = "Clear the attendance log stored on the device (imported attendance is kept)")
    @RequiredPermission(PermissionCode.SETTINGS_EDIT)
    @PostMapping("/{id}/clear-attendance")
    public Response<DeviceLogClearResultDto> clearAttendance(@PathVariable Long id) {
        DeviceLogClearResultDto result = syncService.clearDeviceLog(id);
        return Response.success(result, result.getMessage());
    }

    // ------------------------------------------------------------------ users

    @Operation(summary = "Employees and their device credentials (Manage Users)")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}/employees")
    public Response<SyncEmployeesDto> employeesForSync(@PathVariable Long id) {
        return Response.success(syncService.employeesForSync(id));
    }

    @Operation(summary = "Write one employee to the device (every active employee when employeeId is empty, as PHP did)")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PostMapping("/{id}/add-employee")
    public Response<UserSyncResultDto> addEmployee(@PathVariable Long id, @RequestBody(required = false) AddEmployeeRequestDto request) {
        Long employeeId = request == null ? null : request.getEmployeeId();
        UserSyncResultDto result = employeeId == null ? syncService.syncUsers(id) : syncService.addEmployee(id, employeeId);
        return Response.success(result, result.getMessage());
    }

    @Operation(summary = "Write every active employee to the device")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PostMapping("/{id}/sync-users")
    public Response<UserSyncResultDto> syncUsers(@PathVariable Long id) {
        UserSyncResultDto result = syncService.syncUsers(id);
        return Response.success(result, result.getMessage());
    }

    @Operation(summary = "Read the device users and update the matching employees' card number and password")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PostMapping("/{id}/import-users")
    public Response<UserImportResultDto> importUsers(@PathVariable Long id) {
        UserImportResultDto result = syncService.importUsers(id);
        return Response.success(result, result.getMessage());
    }

    @Operation(summary = "Generate the missing biometric ID, card number and device password of an employee")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PostMapping("/employees/{employeeId}/generate-credentials")
    public Response<BiometricCredentialsDto> generateCredentials(@PathVariable Long employeeId) {
        BiometricCredentialsDto credentials = syncService.generateCredentials(employeeId);
        return Response.success(credentials, "Biometric credentials generated for " + credentials.getEmployeeName());
    }
}
