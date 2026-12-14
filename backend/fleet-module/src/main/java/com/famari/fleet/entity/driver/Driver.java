package com.famari.fleet.entity.driver;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.enums.driver.DriverStatus;
import com.famari.hr.entity.employee.Employee;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "drivers" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "drivers",
    indexes = {
        @Index(name = "drivers_employee_id_foreign", columnList = "employee_id")
    })
public class Driver extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Column(name = "license_number", nullable = false, unique = true, length = 255)
    private String licenseNumber;

    @Column(name = "first_name", nullable = false, length = 255)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 255)
    private String lastName;

    @Column(name = "phone", length = 255)
    private String phone;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "license_expiry", nullable = false)
    private LocalDate licenseExpiry;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private DriverStatus status = DriverStatus.ACTIVE;
}
