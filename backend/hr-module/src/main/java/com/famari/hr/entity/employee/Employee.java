package com.famari.hr.entity.employee;

import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "employees" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employees")
public class Employee extends BaseEntity {

    @Column(name = "employee_number", nullable = false, unique = true, length = 255)
    private String employeeNumber;

    @Column(name = "card_number", length = 20)
    private String cardNumber;

    @Column(name = "device_password", length = 8)
    private String devicePassword;

    @Column(name = "biometric_id")
    private Integer biometricId;

    @Column(name = "biometric_enrolled", nullable = false)
    private Boolean biometricEnrolled = false;

    @Column(name = "last_device_sync")
    private LocalDateTime lastDeviceSync;

    @Column(name = "device_access", columnDefinition = "TEXT")
    private String deviceAccess;

    @Column(name = "first_name", nullable = false, length = 255)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 255)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "position", length = 100)
    private String position;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "basic_salary", nullable = false, precision = 12, scale = 2)
    private BigDecimal basicSalary = new BigDecimal("0.00");

    @Column(name = "hourly_rate", precision = 8, scale = 2)
    private BigDecimal hourlyRate;

    @Column(name = "bank_account_number", length = 50)
    private String bankAccountNumber;

    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
