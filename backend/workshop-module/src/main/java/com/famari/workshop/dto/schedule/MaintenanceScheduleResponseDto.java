package com.famari.workshop.dto.schedule;

import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Maintenance schedule row (PHP workshop/schedules/index).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceScheduleResponseDto {

    private Long id;
    private Long vehicleId;
    private String vehicleRegistrationNumber;
    private String vehicleMake;
    private String vehicleModel;
    private String scheduleType;
    private LocalDateTime scheduledDate;
    private LocalDateTime nextServiceDate;
    private String description;
    private BigDecimal estimatedHours;
    private String assignedTo;
    private MaintenanceSchedulePriority priority;
    private MaintenanceScheduleStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
