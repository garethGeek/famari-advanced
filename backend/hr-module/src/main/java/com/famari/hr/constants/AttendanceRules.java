package com.famari.hr.constants;

import java.time.LocalTime;

/**
 * Working-day rules used to grade attendance (PHP Attendance::determineStatus / calculateOvertimeHours).
 */
public final class AttendanceRules {

    private AttendanceRules() {
    }

    /** Arrivals after this time are LATE. */
    public static final LocalTime STANDARD_START = LocalTime.of(9, 0);

    /** Departures before this time are EARLY_DEPARTURE. */
    public static final LocalTime STANDARD_END = LocalTime.of(17, 0);

    /** Minutes in a standard working day (8 hours); minutes above it are overtime. */
    public static final int STANDARD_WORK_MINUTES = 8 * 60;
}
