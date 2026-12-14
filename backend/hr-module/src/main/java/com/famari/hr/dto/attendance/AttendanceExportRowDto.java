package com.famari.hr.dto.attendance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One CSV row of the attendance export (PHP HRController::exportAttendance columns, already formatted).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceExportRowDto {

    private String employeeNumber;
    private String employeeName;
    private String department;
    private String date;
    private String checkIn;
    private String checkOut;
    /** "H:MM", empty when check-in or check-out is missing. */
    private String hoursWorked;
    private String status;
    /** Manual or Device. */
    private String source;
    private String device;
    private String notes;
}
