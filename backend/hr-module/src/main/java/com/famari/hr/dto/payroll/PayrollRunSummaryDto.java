package com.famari.hr.dto.payroll;

import com.famari.hr.enums.payroll.PayrollStatus;
import com.famari.hr.enums.payroll.PayrollType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One row of the payroll list (PHP hr/payroll table: Payroll ID, Period, Employees, Total Amount,
 * Status, Processed Date). Built by a JPQL constructor expression: keep the field order.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollRunSummaryDto {

    private String payrollNumber;
    private PayrollType payrollType;
    private LocalDate payPeriodStart;
    private LocalDate payPeriodEnd;
    private LocalDate payDate;
    private PayrollStatus status;
    private Long employeeCount;
    private BigDecimal totalGross;
    private BigDecimal totalDeductions;
    private BigDecimal totalNet;
    private LocalDateTime processedAt;
    private LocalDateTime createdAt;
}
