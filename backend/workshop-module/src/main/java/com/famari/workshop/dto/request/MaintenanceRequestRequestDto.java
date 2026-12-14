package com.famari.workshop.dto.request;

import com.famari.workshop.enums.request.MaintenanceRequestMaintenanceType;
import com.famari.workshop.enums.request.MaintenanceRequestPriority;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
 * New maintenance request (PHP MaintenanceWorkflowController::store). The title is generated.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequestRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    @NotBlank(message = "Requested by is required")
    @Size(max = 255, message = "Requested by may not be longer than 255 characters")
    private String requestedBy;

    @NotBlank(message = "Description is required")
    @Size(max = 10000, message = "Description may not be longer than 10000 characters")
    private String description;

    @NotNull(message = "Priority is required")
    private MaintenanceRequestPriority priority;

    @NotNull(message = "Maintenance type is required")
    private MaintenanceRequestMaintenanceType maintenanceType;

    private LocalDate scheduledDate;

    @DecimalMin(value = "0", message = "Estimated hours may not be negative")
    @DecimalMax(value = "999999.99", message = "Estimated hours is too large")
    private BigDecimal estimatedHours;

    @Size(max = 10000, message = "Notes may not be longer than 10000 characters")
    private String notes;
}
