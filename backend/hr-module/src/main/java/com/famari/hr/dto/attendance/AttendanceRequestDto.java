package com.famari.hr.dto.attendance;

import com.famari.hr.enums.attendance.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Manual attendance entry (PHP HRController::storeAttendance / updateAttendance).
 * Times are "HH:mm"; check-out must be after check-in (checked in the service).
 */
@Getter
@Setter
@NoArgsConstructor
public class AttendanceRequestDto {

    @NotNull(message = "Employee is required")
    private Long employeeId;

    @NotNull(message = "Attendance date is required")
    private LocalDate attendanceDate;

    @NotNull(message = "Check-in time is required")
    private LocalTime checkInTime;

    private LocalTime checkOutTime;

    @NotNull(message = "Status is required")
    private AttendanceStatus status;

    @Size(max = 500, message = "Notes may not be longer than 500 characters")
    private String notes;
}
