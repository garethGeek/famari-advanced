package com.famari.fleet.dto.driver;

import com.famari.common.util.StringUtil;
import com.famari.fleet.enums.driver.DriverStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * New driver (PHP FleetController::storeDriver).
 * With employeeId the driver is a staff driver and names, email and phone are copied from the employee;
 * without it the driver is external and first/last name are required.
 */
@Getter
@Setter
@NoArgsConstructor
public class DriverCreateRequestDto {

    /** employees.id for a staff driver; null for an external driver. */
    private Long employeeId;

    @Size(max = 255, message = "First name may not be longer than 255 characters")
    private String firstName;

    @Size(max = 255, message = "Last name may not be longer than 255 characters")
    private String lastName;

    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email may not be longer than 255 characters")
    private String email;

    @Size(max = 20, message = "Phone may not be longer than 20 characters")
    private String phone;

    @NotBlank(message = "License number is required")
    @Size(max = 255, message = "License number may not be longer than 255 characters")
    private String licenseNumber;

    @NotNull(message = "License expiry is required")
    @Future(message = "License expiry must be a date after today")
    private LocalDate licenseExpiry;

    @NotNull(message = "Status is required")
    private DriverStatus status;

    @AssertTrue(message = "First name is required for an external driver")
    public boolean isFirstNameProvided() {
        return employeeId != null || StringUtil.hasText(firstName);
    }

    @AssertTrue(message = "Last name is required for an external driver")
    public boolean isLastNameProvided() {
        return employeeId != null || StringUtil.hasText(lastName);
    }
}
