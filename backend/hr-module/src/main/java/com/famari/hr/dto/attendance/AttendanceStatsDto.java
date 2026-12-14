package com.famari.hr.dto.attendance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Today's attendance cards (PHP HRController::attendanceStats). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceStatsDto {

    private long totalEmployees;
    private long present;
    private long absent;
    private long late;
    private long total;
}
