package com.famari.hr.service.attendance;

import com.famari.hr.dto.attendance.AttendanceExportRowDto;
import com.famari.hr.dto.attendance.AttendanceRequestDto;
import com.famari.hr.dto.attendance.AttendanceResponseDto;
import com.famari.hr.dto.attendance.AttendanceStatsDto;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    /**
     * PHP HRController::attendance. Dates default to the first day of the month .. today; ordered by
     * date desc, check-in asc. deviceId = zkteco_devices.device_id (rows pulled from that device).
     */
    Page<AttendanceResponseDto> search(LocalDate startDate, LocalDate endDate, Long employeeId, String department,
                                       String deviceId, int page, int size);

    /** PHP HRController::attendanceStats (today). */
    AttendanceStatsDto todayStats();

    /** PHP HRController::exportAttendance rows (same filters as the list, not paged). */
    List<AttendanceExportRowDto> export(LocalDate startDate, LocalDate endDate, Long employeeId, String department, String deviceId);

    AttendanceResponseDto getById(Long id);

    AttendanceResponseDto create(AttendanceRequestDto request);

    AttendanceResponseDto update(Long id, AttendanceRequestDto request);

    void delete(Long id);
}
