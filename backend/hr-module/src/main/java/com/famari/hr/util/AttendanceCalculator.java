package com.famari.hr.util;

import com.famari.hr.constants.AttendanceRules;
import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.enums.attendance.AttendanceStatus;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Attendance arithmetic from the PHP Attendance model. The columns total_hours and overtime_hours
 * hold MINUTES (PHP calculateTotalHours() returns diffInMinutes and the "formatted" accessor divides by 60).
 */
public final class AttendanceCalculator {

    private AttendanceCalculator() {
    }

    /** Minutes between check-in and check-out; 0 when either is missing or check-out is not after check-in. */
    public static int workedMinutes(LocalTime checkIn, LocalTime checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            return 0;
        }
        return (int) Duration.between(checkIn, checkOut).toMinutes();
    }

    /** Minutes above the standard 8-hour day. */
    public static int overtimeMinutes(LocalTime checkIn, LocalTime checkOut) {
        return Math.max(0, workedMinutes(checkIn, checkOut) - AttendanceRules.STANDARD_WORK_MINUTES);
    }

    /** PHP Attendance::determineStatus(). */
    public static AttendanceStatus determineStatus(LocalTime checkIn, LocalTime checkOut) {
        if (checkIn == null) {
            return AttendanceStatus.ABSENT;
        }
        if (checkIn.isAfter(AttendanceRules.STANDARD_START)) {
            return AttendanceStatus.LATE;
        }
        if (checkOut != null) {
            if (workedMinutes(checkIn, checkOut) > AttendanceRules.STANDARD_WORK_MINUTES) {
                return AttendanceStatus.OVERTIME;
            }
            if (checkOut.isBefore(AttendanceRules.STANDARD_END)) {
                return AttendanceStatus.EARLY_DEPARTURE;
            }
        }
        return AttendanceStatus.PRESENT;
    }

    /** Recomputes total_hours / overtime_hours (minutes) from the check-in/out times. */
    public static void applyTotals(Attendance attendance) {
        attendance.setTotalHours(workedMinutes(attendance.getCheckInTime(), attendance.getCheckOutTime()));
        attendance.setOvertimeHours(overtimeMinutes(attendance.getCheckInTime(), attendance.getCheckOutTime()));
    }
}
