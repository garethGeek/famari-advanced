package com.famari.workshop.dto.jobcard;

import com.famari.workshop.enums.jobcard.JobCardPriority;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Create / update a job card (PHP JobCardController@store and @update validation).
 * maintenanceRequestId is only read on create; on update the vehicle can be changed
 * (the PHP edit form offers a "change vehicle" dialog).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCardRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    private Long maintenanceRequestId;

    /** employees.id of the assigned technician (PHP assigned_to). */
    private Long assignedToId;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must have at most 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Priority is required")
    private JobCardPriority priority;

    private String diagnosis;

    @DecimalMin(value = "0", message = "Estimated cost cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Estimated cost must have at most 8 digits and 2 decimals")
    private BigDecimal estimatedCost;

    @Min(value = 0, message = "Estimated hours cannot be negative")
    private Integer estimatedHours;

    @Min(value = 0, message = "Current mileage cannot be negative")
    private Integer currentMileage;

    private String notes;
}
