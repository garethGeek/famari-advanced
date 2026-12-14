package com.famari.hr.controller.attendance;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.hr.dto.attendance.AttendanceExportRowDto;
import com.famari.hr.dto.attendance.AttendanceRequestDto;
import com.famari.hr.dto.attendance.AttendanceResponseDto;
import com.famari.hr.dto.attendance.AttendanceStatsDto;
import com.famari.hr.service.attendance.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;

/**
 * Attendance (PHP HRController attendance / storeAttendance / updateAttendance / destroyAttendance /
 * exportAttendance / attendanceStats, routes hr.attendance.*).
 */
@Tag(name = "HR - Attendance")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/hr/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @Operation(summary = "Attendance records (default: this month up to today), date desc then check-in asc")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping
    public PageResponse<AttendanceResponseDto> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String deviceId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "50") int size) {
        return PageResponse.success(attendanceService.search(startDate, endDate, employeeId, department, deviceId, page, size));
    }

    @Operation(summary = "Today's cards: total employees, present, absent, late")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/stats")
    public Response<AttendanceStatsDto> stats() {
        return Response.success(attendanceService.todayStats());
    }

    @Operation(summary = "Rows of the CSV export (same filters as the list, not paged)")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/export")
    public ListResponse<AttendanceExportRowDto> export(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String deviceId) {
        return ListResponse.success(attendanceService.export(startDate, endDate, employeeId, department, deviceId));
    }

    @Operation(summary = "One attendance record")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}")
    public Response<AttendanceResponseDto> get(@PathVariable Long id) {
        return Response.success(attendanceService.getById(id));
    }

    @Operation(summary = "Record attendance by hand (one record per employee and date)")
    @RequiredPermission(PermissionCode.HR_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<AttendanceResponseDto> create(@Valid @RequestBody AttendanceRequestDto request) {
        return Response.success(attendanceService.create(request), "Attendance recorded successfully.");
    }

    @Operation(summary = "Update an attendance record")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PutMapping("/{id}")
    public Response<AttendanceResponseDto> update(@PathVariable Long id, @Valid @RequestBody AttendanceRequestDto request) {
        return Response.success(attendanceService.update(id, request), "Attendance updated successfully.");
    }

    @Operation(summary = "Delete an attendance record")
    @RequiredPermission(PermissionCode.HR_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        attendanceService.delete(id);
        return Response.success("Attendance record deleted successfully.");
    }
}
