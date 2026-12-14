package com.famari.workshop.dto.maintenance;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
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

/**
 * Create or update a maintenance record (PHP WorkshopController::storeMaintenance / ::updateMaintenance).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRecordRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    /** oil_change, tire_replacement, brake_service, engine_service, transmission_service, inspection, repair, emergency. */
    @NotBlank(message = "Type is required")
    @Size(max = 255, message = "Type may not be longer than 255 characters")
    private String type;

    @NotBlank(message = "Description is required")
    @Size(max = 10000, message = "Description may not be longer than 10000 characters")
    private String description;

    @NotNull(message = "Cost is required")
    @DecimalMin(value = "0", message = "Cost may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Cost may have at most 8 digits and 2 decimals")
    private BigDecimal cost;

    @NotNull(message = "Service date is required")
    private LocalDate serviceDate;

    /** Optional; must be after serviceDate (PHP rule "after:service_date"), checked in the service. */
    private LocalDate nextServiceDate;

    @Min(value = 0, message = "Mileage may not be negative")
    private Integer mileage;

    @Size(max = 255, message = "Service provider may not be longer than 255 characters")
    private String serviceProvider;
}
