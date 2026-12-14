package com.famari.hr.dto.payroll;

import com.famari.hr.enums.payroll.PayrollType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Preview or create a payroll run (PHP hr/payroll/create form).
 * includeAllEmployees = every active employee (of the department, when given), with the
 * per-employee details from "employees" applied; otherwise only the employees listed are paid.
 */
@Getter
@Setter
@NoArgsConstructor
public class PayrollRequestDto {

    @NotNull(message = "Pay period start is required")
    private LocalDate payPeriodStart;

    @NotNull(message = "Pay period end is required")
    private LocalDate payPeriodEnd;

    @NotNull(message = "Pay date is required")
    private LocalDate payDate;

    @NotNull(message = "Payroll type is required")
    private PayrollType payrollType;

    @Size(max = 100, message = "Department may not be longer than 100 characters")
    private String department;

    private boolean includeAllEmployees = true;

    @Valid
    private List<PayrollLineRequestDto> employees = new ArrayList<>();

    @Size(max = 2000, message = "Notes may not be longer than 2000 characters")
    private String notes;
}
