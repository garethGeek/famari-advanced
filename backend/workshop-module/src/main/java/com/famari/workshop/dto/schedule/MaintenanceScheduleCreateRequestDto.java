package com.famari.workshop.dto.schedule;

import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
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
 * Schedule a maintenance (PHP WorkshopController::storeSchedule). The next service date is calculated.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceScheduleCreateRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    /** oil_change, tire_rotation, brake_service, engine_service, inspection, transmission_service, coolant_flush, filter_replacement, general_maintenance. */
    @NotBlank(message = "Maintenance type is required")
    @Size(max = 255, message = "Maintenance type may not be longer than 255 characters")
    private String scheduleType;

    /** PHP rule "after:today". */
    @NotNull(message = "Scheduled date is required")
    @Future(message = "The scheduled date must be a date after today")
    private LocalDate scheduledDate;

    @Size(max = 10000, message = "Description may not be longer than 10000 characters")
    private String description;

    @DecimalMin(value = "0", message = "Estimated hours may not be negative")
    @DecimalMax(value = "999.99", message = "Estimated hours may not be greater than 999.99")
    private BigDecimal estimatedHours;

    @Size(max = 255, message = "Assigned to may not be longer than 255 characters")
    private String assignedTo;

    /** Defaults to NORMAL. */
    private MaintenanceSchedulePriority priority;
}
