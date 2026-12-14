package com.famari.hr.dto.payroll;

import com.famari.hr.enums.payroll.PayrollStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** One employee line of a payroll run (or of a preview, where id/status/payslip are empty). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollEntryResponseDto {

    private Long id;
    private Long employeeId;
    private String employeeNumber;
    private String employeeName;
    private String department;
    private String position;
    private BigDecimal basicSalary;
    private BigDecimal hourlyRate;
    private BigDecimal basicPay;
    private BigDecimal overtimeHours;
    private BigDecimal overtimePay;
    private BigDecimal allowances;
    private BigDecimal bonus;
    private BigDecimal commission;
    private BigDecimal grossPay;
    private BigDecimal taxDeduction;
    private BigDecimal nssfDeduction;
    private BigDecimal nhifDeduction;
    private BigDecimal otherDeductions;
    private BigDecimal totalDeductions;
    private BigDecimal netPay;
    private PayrollStatus status;
    private Long payslipId;
    private String payslipNumber;
}
