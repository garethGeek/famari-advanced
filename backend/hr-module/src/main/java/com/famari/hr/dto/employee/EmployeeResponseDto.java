package com.famari.hr.dto.employee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Employee with its ZKTeco biometric fields (the device password itself is never returned here). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponseDto {

    private Long id;
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private String position;
    private LocalDate hireDate;
    private BigDecimal basicSalary;
    private BigDecimal hourlyRate;
    private String bankAccountNumber;
    private String taxId;
    private Boolean isActive;

    // ZKTeco biometric fields
    private Integer biometricId;
    private String cardNumber;
    private Boolean hasDevicePassword;
    private Boolean biometricEnrolled;
    private LocalDateTime lastDeviceSync;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
