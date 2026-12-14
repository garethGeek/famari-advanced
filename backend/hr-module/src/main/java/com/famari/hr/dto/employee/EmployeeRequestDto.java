package com.famari.hr.dto.employee;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Create / update an employee (PHP HRController::storeEmployee / updateEmployee).
 * employeeNumber is ignored on create (auto-generated EMP-YYYY-NNNN) and required on update.
 */
@Getter
@Setter
@NoArgsConstructor
public class EmployeeRequestDto {

    @Size(max = 255, message = "Employee number may not be longer than 255 characters")
    private String employeeNumber;

    @NotBlank(message = "First name is required")
    @Size(max = 255, message = "First name may not be longer than 255 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 255, message = "Last name may not be longer than 255 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email may not be longer than 255 characters")
    private String email;

    @Size(max = 20, message = "Phone may not be longer than 20 characters")
    private String phone;

    @NotBlank(message = "Department is required")
    @Size(max = 100, message = "Department may not be longer than 100 characters")
    private String department;

    @NotBlank(message = "Position is required")
    @Size(max = 100, message = "Position may not be longer than 100 characters")
    private String position;

    @NotNull(message = "Hire date is required")
    private LocalDate hireDate;

    @NotNull(message = "Basic salary is required")
    @DecimalMin(value = "0.00", message = "Basic salary must be at least 0")
    @Digits(integer = 10, fraction = 2, message = "Basic salary must have at most 10 digits and 2 decimals")
    private BigDecimal basicSalary;

    @DecimalMin(value = "0.00", message = "Hourly rate must be at least 0")
    @Digits(integer = 6, fraction = 2, message = "Hourly rate must have at most 6 digits and 2 decimals")
    private BigDecimal hourlyRate;

    @Size(max = 50, message = "Bank account number may not be longer than 50 characters")
    private String bankAccountNumber;

    @Size(max = 50, message = "Tax ID may not be longer than 50 characters")
    private String taxId;

    /** Defaults to true when omitted (PHP). */
    private Boolean isActive;
}
