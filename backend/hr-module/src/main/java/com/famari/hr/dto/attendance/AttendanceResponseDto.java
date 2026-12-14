package com.famari.hr.dto.attendance;

import com.famari.hr.enums.attendance.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** One attendance day of an employee (manual or from a ZKTeco device). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDto {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String employeeNumber;
    private String department;
    private LocalDate attendanceDate;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    /** Worked minutes (attendances.total_hours holds minutes, as in PHP). */
    private Integer totalMinutes;
    /** Minutes above 8 hours (attendances.overtime_hours). */
    private Integer overtimeMinutes;
    private AttendanceStatus status;
    private String remarks;
    private String notes;
    private Boolean isManualEntry;
    /** zkteco_devices.device_id of the source device, and its name when the device still exists. */
    private String deviceId;
    private String deviceSerial;
    private String deviceName;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
