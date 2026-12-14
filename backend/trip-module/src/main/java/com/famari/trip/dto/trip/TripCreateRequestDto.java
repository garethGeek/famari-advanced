package com.famari.trip.dto.trip;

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
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * New trip (PHP TripController::store and the trips/create form). Start date + time become the
 * departure time; end date (+ end time, default 23:59:59) becomes the arrival time.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripCreateRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    @NotNull(message = "Driver is required")
    private Long driverId;

    @NotNull(message = "Customer is required")
    private Long customerId;

    @NotBlank(message = "Origin is required")
    @Size(max = 255, message = "Origin may not be longer than 255 characters")
    private String origin;

    @NotBlank(message = "Destination is required")
    @Size(max = 255, message = "Destination may not be longer than 255 characters")
    private String destination;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    /** Optional; must be on or after startDate. */
    private LocalDate endDate;

    /** Optional; used only with endDate (default 23:59:59). */
    private LocalTime endTime;

    @DecimalMin(value = "0", message = "Distance may not be negative")
    @Digits(integer = 6, fraction = 2, message = "Distance may have at most 6 digits and 2 decimals")
    private BigDecimal distance;

    /** Trip cost (PHP "cost", stored in total_cost). */
    @DecimalMin(value = "0", message = "Cost may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Cost may have at most 8 digits and 2 decimals")
    private BigDecimal totalCost;

    /** Trip purpose (stored in notes). */
    @Size(max = 500, message = "Purpose may not be longer than 500 characters")
    private String purpose;
}
