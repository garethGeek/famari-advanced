package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Employees and attendance (PHP stats: total_employees, present_today, attendance_rate, total_zkteco_devices, active_zkteco_devices, monthly_payroll).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrStatsDto {

    /** Active employees. */
    private long totalEmployees;
    /** Distinct employees with a non-absent attendance record today. */
    private long presentToday;
    /** presentToday / totalEmployees * 100. */
    private BigDecimal attendanceRate;
    private long totalZktecoDevices;
    private long activeZktecoDevices;
    /** Gross pay of the payroll runs paid this month (cancelled runs excluded); 0 when there are none. */
    private BigDecimal monthlyPayroll;
}
