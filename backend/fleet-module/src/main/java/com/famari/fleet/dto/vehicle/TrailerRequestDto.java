package com.famari.fleet.dto.vehicle;

import com.famari.fleet.enums.vehicle.VehicleStatus;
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
 * Trailer registered together with a vehicle (PHP trailer_* fields of storeVehicle).
 * The trailer is saved as its own vehicle with type TRAILER, fuel type DIESEL and mileage 0.
 */
@Getter
@Setter
@NoArgsConstructor
public class TrailerRequestDto {

    @NotBlank(message = "Trailer make is required")
    @Size(max = 100, message = "Trailer make may not be longer than 100 characters")
    private String make;

    @NotBlank(message = "Trailer model is required")
    @Size(max = 100, message = "Trailer model may not be longer than 100 characters")
    private String model;

    @NotNull(message = "Trailer year is required")
    @VehicleYear
    private Integer year;

    @NotBlank(message = "Trailer registration number is required")
    @Size(max = 255, message = "Trailer registration number may not be longer than 255 characters")
    private String registrationNumber;

    @NotBlank(message = "Trailer chassis number is required")
    @Size(max = 255, message = "Trailer chassis number may not be longer than 255 characters")
    private String chassisNumber;

    @DecimalMin(value = "0", message = "Trailer capacity may not be negative")
    @Digits(integer = 6, fraction = 2, message = "Trailer capacity may have at most 6 digits and 2 decimals")
    private BigDecimal capacity;

    @NotNull(message = "Trailer status is required")
    private VehicleStatus status;

    @Size(max = 50, message = "Trailer color may not be longer than 50 characters")
    private String color;

    @DecimalMin(value = "0", message = "Trailer purchase price may not be negative")
    @Digits(integer = 10, fraction = 2, message = "Trailer purchase price may have at most 10 digits and 2 decimals")
    private BigDecimal purchasePrice;

    private LocalDate purchaseDate;

    @Size(max = 100, message = "Trailer insurance provider may not be longer than 100 characters")
    private String insuranceProvider;

    private LocalDate insuranceExpiry;

    private LocalDate registrationExpiry;

    private LocalDate fitnessExpiry;

    private String notes;
}
