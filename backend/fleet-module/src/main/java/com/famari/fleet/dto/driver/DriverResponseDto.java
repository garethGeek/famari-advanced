package com.famari.fleet.dto.driver;

import com.famari.fleet.enums.driver.DriverStatus;
import com.famari.fleet.enums.driver.DriverType;
import com.famari.fleet.enums.driver.LicenseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverResponseDto {

    private Long id;
    private String firstName;
    private String lastName;
    /** "First Last" (PHP Driver::getNameAttribute). */
    private String fullName;
    private String licenseNumber;
    private LocalDate licenseExpiry;
    private LicenseStatus licenseStatus;
    /** Days from today to the licence expiry (negative when expired). */
    private Long daysToLicenseExpiry;
    private String phone;
    private String email;
    private DriverStatus status;

    /** EMPLOYEE when linked to an employee, EXTERNAL otherwise (PHP driver_type / driver_details). */
    private DriverType driverType;
    private Long employeeId;
    private String employeeNumber;
    private String department;
    private String position;
    private LocalDate hireDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Only on GET /{id}: number of trips and the latest ones. */
    private Long totalTrips;
    private List<DriverTripDto> recentTrips;
}
