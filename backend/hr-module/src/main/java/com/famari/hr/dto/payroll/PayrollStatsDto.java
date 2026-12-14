package com.famari.hr.dto.payroll;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Payroll cards (PHP hr/payroll: Total Payroll, Processed, Pending, This Month). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollStatsDto {

    /** Net pay of all processed runs. */
    private BigDecimal totalPayroll;
    private long processedRuns;
    private long pendingRuns;
    /** Runs whose pay period starts in the current month. */
    private long thisMonthRuns;
}
