package com.famari.fleet.dto.driver;

import com.famari.fleet.enums.driver.DriverStatus;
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
 * Driver changes (PHP FleetController::updateDriver). The employee link is not changed here.
 */
@Getter
@Setter
@NoArgsConstructor
public class DriverUpdateRequestDto {

    @NotBlank(message = "First name is required")
    @Size(max = 255, message = "First name may not be longer than 255 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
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
}
