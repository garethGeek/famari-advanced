package com.famari.hr.dto.payroll;

import com.famari.hr.enums.payroll.PayrollType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A payslip with the pay breakdown of its payroll entry. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayslipResponseDto {

    private Long id;
    private String payslipNumber;
    private LocalDate generatedDate;
    private String filePath;
    private Boolean isSent;
    private LocalDateTime sentAt;

    private Long employeeId;
    private String employeeNumber;
    private String employeeName;
    private String department;
    private String position;
    private String bankAccountNumber;
    private String taxId;

    private Long payrollEntryId;
    private String payrollNumber;
    private PayrollType payrollType;
    private LocalDate payPeriodStart;
    private LocalDate payPeriodEnd;
    private LocalDate payDate;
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
}
