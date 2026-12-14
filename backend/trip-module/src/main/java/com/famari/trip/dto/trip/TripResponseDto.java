package com.famari.trip.dto.trip;

import com.famari.customer.enums.customer.CustomerType;
import com.famari.trip.enums.trip.TripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripResponseDto {

    private Long id;
    /** TRP-000001 (display number used by the PHP trip list). */
    private String tripNumber;

    private Long vehicleId;
    private String vehicleRegistrationNumber;
    /** "Make Model". */
    private String vehicleName;

    private Long driverId;
    private String driverName;
    private String driverPhone;
    private String driverLicenseNumber;

    private Long customerId;
    private String customerName;
    private CustomerType customerType;
    private String customerPhone;

    private String origin;
    private String destination;
    /** "origin → destination" (PHP Trip::route accessor). */
    private String route;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal distance;
    private BigDecimal fuelCost;
    private BigDecimal totalCost;
    private BigDecimal cargoWeight;
    private TripStatus status;
    /** Purpose / cargo description. */
    private String notes;
    /** Arrival time passed and the trip is neither completed nor cancelled (PHP Trip::is_overdue). */
    private boolean overdue;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
