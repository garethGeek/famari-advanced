package com.famari.fleet.dto.vehicle;

import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.fleet.enums.vehicle.VehicleType;
import com.famari.fleet.validation.VehicleYear;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Vehicle fields (PHP FleetController::storeVehicle / updateVehicle validation).
 */
@Getter
@Setter
@NoArgsConstructor
public class VehicleRequestDto {

    @NotBlank(message = "Make is required")
    @Size(max = 100, message = "Make may not be longer than 100 characters")
    private String make;

    @NotBlank(message = "Model is required")
    @Size(max = 100, message = "Model may not be longer than 100 characters")
    private String model;

    @NotNull(message = "Year is required")
    @VehicleYear
    private Integer year;

    @NotBlank(message = "Registration number is required")
    @Size(max = 255, message = "Registration number may not be longer than 255 characters")
    private String registrationNumber;

    @NotBlank(message = "Chassis number is required")
    @Size(max = 255, message = "Chassis number may not be longer than 255 characters")
    private String chassisNumber;

    @NotNull(message = "Fuel type is required")
    private VehicleFuelType fuelType;

    @NotNull(message = "Vehicle type is required")
    private VehicleType type;

    @DecimalMin(value = "0", message = "Capacity may not be negative")
    @Digits(integer = 6, fraction = 2, message = "Capacity may have at most 6 digits and 2 decimals")
    private BigDecimal capacity;

    @NotNull(message = "Status is required")
    private VehicleStatus status;

    @DecimalMin(value = "0", message = "Current mileage may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Current mileage may have at most 8 digits and 2 decimals")
    private BigDecimal currentMileage;

    @Size(max = 50, message = "Color may not be longer than 50 characters")
    private String color;

    @Size(max = 255, message = "Engine number may not be longer than 255 characters")
    private String engineNumber;

    @DecimalMin(value = "0", message = "Purchase price may not be negative")
    @Digits(integer = 10, fraction = 2, message = "Purchase price may have at most 10 digits and 2 decimals")
    private BigDecimal purchasePrice;

    private LocalDate purchaseDate;

    @Size(max = 100, message = "Insurance provider may not be longer than 100 characters")
    private String insuranceProvider;

    @Size(max = 255, message = "Insurance policy number may not be longer than 255 characters")
    private String insurancePolicyNumber;

    private LocalDate insuranceExpiry;

    private LocalDate registrationExpiry;

    private LocalDate fitnessExpiry;

    private String notes;
}
