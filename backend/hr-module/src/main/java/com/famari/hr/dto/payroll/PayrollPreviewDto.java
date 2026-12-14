package com.famari.hr.dto.payroll;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/** Calculated payroll before saving (PHP "Payroll Summary": Employees, Gross Pay, Deductions, Net Pay). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollPreviewDto {

    private int employeeCount;
    private BigDecimal totalGross;
    private BigDecimal totalDeductions;
    private BigDecimal totalNet;
    private List<PayrollEntryResponseDto> entries;
}
