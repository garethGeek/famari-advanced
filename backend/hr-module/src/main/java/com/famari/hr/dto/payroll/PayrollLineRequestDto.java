package com.famari.hr.dto.payroll;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Per-employee payroll details (PHP "Employee Payroll Details" modal). Every amount is optional:
 * basic pay defaults to the employee's basic salary (regular runs), overtime hours default to the
 * overtime recorded in attendance for the period, everything else defaults to 0.
 */
@Getter
@Setter
@NoArgsConstructor
public class PayrollLineRequestDto {

    @NotNull(message = "Employee is required")
    private Long employeeId;

    @DecimalMin(value = "0.00", message = "Basic pay must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Basic pay must have at most 10 digits and 2 decimals")
    private BigDecimal basicPay;

    @DecimalMin(value = "0.00", message = "Overtime hours must be at least 0")
    @Digits(integer = 6, fraction = 2, message = "Overtime hours must have at most 6 digits and 2 decimals")
    private BigDecimal overtimeHours;

    @DecimalMin(value = "0.00", message = "Allowances must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Allowances must have at most 10 digits and 2 decimals")
    private BigDecimal allowances;

    @DecimalMin(value = "0.00", message = "Bonus must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Bonus must have at most 10 digits and 2 decimals")
    private BigDecimal bonus;

    @DecimalMin(value = "0.00", message = "Commission must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Commission must have at most 10 digits and 2 decimals")
    private BigDecimal commission;

    @DecimalMin(value = "0.00", message = "Tax deduction must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Tax deduction must have at most 10 digits and 2 decimals")
    private BigDecimal taxDeduction;

    @DecimalMin(value = "0.00", message = "NSSF deduction must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "NSSF deduction must have at most 10 digits and 2 decimals")
    private BigDecimal nssfDeduction;

    @DecimalMin(value = "0.00", message = "NHIF deduction must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "NHIF deduction must have at most 10 digits and 2 decimals")
    private BigDecimal nhifDeduction;

    @DecimalMin(value = "0.00", message = "Other deductions must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Other deductions must have at most 10 digits and 2 decimals")
    private BigDecimal otherDeductions;
}
