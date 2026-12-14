package com.famari.trip.dto.trip;

import com.famari.trip.enums.trip.TripStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Edit a trip (PHP TripController::update and the trips/edit form). A status change sends SMS
 * to the driver and the customer.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripUpdateRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    @NotNull(message = "Driver is required")
    private Long driverId;

    @NotNull(message = "Customer is required")
    private Long customerId;

    /** Pickup location. */
    @NotBlank(message = "Pickup location is required")
    @Size(max = 255, message = "Pickup location may not be longer than 255 characters")
    private String origin;

    /** Delivery location. */
    @NotBlank(message = "Delivery location is required")
    @Size(max = 255, message = "Delivery location may not be longer than 255 characters")
    private String destination;

    /** Pickup date and time. */
    @NotNull(message = "Pickup date is required")
    private LocalDateTime departureTime;

    /** Expected delivery date and time; must be after the pickup date. */
    @NotNull(message = "Expected delivery date is required")
    private LocalDateTime arrivalTime;

    @NotNull(message = "Status is required")
    private TripStatus status;

    @NotBlank(message = "Cargo description is required")
    @Size(max = 5000, message = "Cargo description may not be longer than 5000 characters")
    private String cargoDescription;

    @NotNull(message = "Cargo weight is required")
    @DecimalMin(value = "0", message = "Cargo weight may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Cargo weight may have at most 8 digits and 2 decimals")
    private BigDecimal cargoWeight;

    /** Trip cost (stored in total_cost). */
    @NotNull(message = "Trip cost is required")
    @DecimalMin(value = "0", message = "Trip cost may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Trip cost may have at most 8 digits and 2 decimals")
    private BigDecimal totalCost;

    @DecimalMin(value = "0", message = "Distance may not be negative")
    @Digits(integer = 6, fraction = 2, message = "Distance may have at most 6 digits and 2 decimals")
    private BigDecimal distance;

    @DecimalMin(value = "0", message = "Fuel cost may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Fuel cost may have at most 8 digits and 2 decimals")
    private BigDecimal fuelCost;
}
