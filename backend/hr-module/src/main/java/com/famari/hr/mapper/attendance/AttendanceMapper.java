package com.famari.hr.mapper.attendance;

import com.famari.hr.dto.attendance.AttendanceResponseDto;
import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.mapper.employee.EmployeeMapper;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Call inside a transaction (employee / creator are lazy unless fetched with an entity graph). */
@Component
public class AttendanceMapper {

    /**
     * @param deviceNames zkteco_devices.device_id -> name, for the "Source" column (may be empty)
     */
    public AttendanceResponseDto toDto(Attendance a, Map<String, String> deviceNames) {
        Employee e = a.getEmployee();
        return AttendanceResponseDto.builder()
                .id(a.getId())
                .employeeId(e == null ? null : e.getId())
                .employeeName(EmployeeMapper.fullName(e))
                .employeeNumber(e == null ? a.getEmployeeNumber() : e.getEmployeeNumber())
                .department(e == null ? null : e.getDepartment())
                .attendanceDate(a.getAttendanceDate())
                .checkInTime(a.getCheckInTime())
                .checkOutTime(a.getCheckOutTime())
                .totalMinutes(a.getTotalHours())
                .overtimeMinutes(a.getOvertimeHours())
                .status(a.getStatus())
                .remarks(a.getRemarks())
                .notes(a.getNotes())
                .isManualEntry(Boolean.TRUE.equals(a.getIsManualEntry()))
                .deviceId(a.getDeviceId())
                .deviceSerial(a.getDeviceSerial())
                .deviceName(a.getDeviceId() == null ? null : deviceNames.get(a.getDeviceId()))
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }

    /** Detail: also the name of the user who entered the record. */
    public AttendanceResponseDto toDetailDto(Attendance a, Map<String, String> deviceNames) {
        AttendanceResponseDto dto = toDto(a, deviceNames);
        dto.setCreatedByName(a.getCreatedByUser() == null ? a.getCreatedBy() : a.getCreatedByUser().getName());
        return dto;
    }
}
