package com.famari.fuel.dto.record;

import com.famari.fuel.constants.FuelConstants;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Fuel record (PHP FuelController::storeRecord / updateRecord validation).
 * The total cost is always computed as liters x price per liter.
 */
@Getter
@Setter
@NoArgsConstructor
public class FuelRecordRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    private Long driverId;

    @NotBlank(message = "Fuel type is required")
    @Pattern(regexp = FuelConstants.FUEL_TYPE_PATTERN, message = "Fuel type must be petrol or diesel")
    private String fuelType;

    @NotNull(message = "Liters is required")
    @Min(value = 1, message = "Liters must be at least 1")
    private Integer liters;

    @NotNull(message = "Price per liter is required")
    @Min(value = 1, message = "Price per liter must be at least 1")
    private Integer pricePerLiter;

    @Min(value = 0, message = "Odometer reading may not be negative")
    private Integer odometerReading;

    @NotNull(message = "Fuel date is required")
    private LocalDate fuelDate;

    @Size(max = 255, message = "Fuel station may not be longer than 255 characters")
    private String fuelStation;

    private String notes;
}
