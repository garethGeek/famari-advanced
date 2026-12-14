package com.famari.fuel.dto.station;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Fuel station (PHP FuelController::storeStation / updateStation validation).
 */
@Getter
@Setter
@NoArgsConstructor
public class FuelStationRequestDto {

    @NotBlank(message = "Station name is required")
    @Size(max = 255, message = "Station name may not be longer than 255 characters")
    private String name;

    @Size(max = 255, message = "Brand may not be longer than 255 characters")
    private String brand;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address may not be longer than 255 characters")
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 255, message = "City may not be longer than 255 characters")
    private String city;

    @Size(max = 255, message = "State may not be longer than 255 characters")
    private String state;

    @Size(max = 20, message = "Postal code may not be longer than 20 characters")
    private String postalCode;

    @Size(max = 20, message = "Phone may not be longer than 20 characters")
    private String phone;

    @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
    private BigDecimal latitude;

    @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
    private BigDecimal longitude;

    @DecimalMin(value = "0", message = "Diesel price may not be negative")
    @Digits(integer = 5, fraction = 3, message = "Diesel price may have at most 5 digits and 3 decimals")
    private BigDecimal currentDieselPrice;

    @DecimalMin(value = "0", message = "Petrol price may not be negative")
    @Digits(integer = 5, fraction = 3, message = "Petrol price may have at most 5 digits and 3 decimals")
    private BigDecimal currentPetrolPrice;

    /** e.g. car_wash, repair, convenience_store, atm. */
    private List<@Size(max = 50, message = "A service name may not be longer than 50 characters") String> services =
            new ArrayList<>();

    private String notes;

    /** Null keeps the current value (new stations are active). */
    private Boolean active;
}
