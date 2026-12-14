package com.famari.workshop.dto.schedule;

import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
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
 * Edit a schedule (the PHP list had an edit button without a route). Unlike creation the date may be in
 * the past, so finished schedules can be marked completed.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceScheduleUpdateRequestDto {

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    @NotBlank(message = "Maintenance type is required")
    @Size(max = 255, message = "Maintenance type may not be longer than 255 characters")
    private String scheduleType;

    @NotNull(message = "Scheduled date is required")
    private LocalDate scheduledDate;

    @Size(max = 10000, message = "Description may not be longer than 10000 characters")
    private String description;

    @DecimalMin(value = "0", message = "Estimated hours may not be negative")
    @DecimalMax(value = "999.99", message = "Estimated hours may not be greater than 999.99")
    private BigDecimal estimatedHours;

    @Size(max = 255, message = "Assigned to may not be longer than 255 characters")
    private String assignedTo;

    @NotNull(message = "Priority is required")
    private MaintenanceSchedulePriority priority;

    @NotNull(message = "Status is required")
    private MaintenanceScheduleStatus status;
}
