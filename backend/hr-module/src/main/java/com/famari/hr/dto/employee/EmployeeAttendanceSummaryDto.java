package com.famari.hr.dto.employee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** PHP Employee::getAttendanceSummary($startDate, $endDate). Minutes as stored in attendances. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeAttendanceSummaryDto {

    private Long employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private long totalDays;
    private long presentDays;
    private long absentDays;
    private long lateDays;
    private long overtimeDays;
    private long totalMinutes;
    private long overtimeMinutes;
}
