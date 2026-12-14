package com.famari.workshop.mapper.schedule;

import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.workshop.dto.schedule.MaintenanceScheduleResponseDto;
import com.famari.workshop.entity.schedule.MaintenanceSchedule;
import org.springframework.stereotype.Component;

/**
 * MaintenanceSchedule -> DTO. Call inside a transaction (vehicle is lazy) or with the vehicle fetched.
 */
@Component
public class MaintenanceScheduleMapper {

    public MaintenanceScheduleResponseDto toDto(MaintenanceSchedule schedule) {
        Vehicle vehicle = schedule.getVehicle();
        return MaintenanceScheduleResponseDto.builder()
                .id(schedule.getId())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleMake(vehicle == null ? null : vehicle.getMake())
                .vehicleModel(vehicle == null ? null : vehicle.getModel())
                .scheduleType(schedule.getScheduleType())
                .scheduledDate(schedule.getScheduledDate())
                .nextServiceDate(schedule.getNextServiceDate())
                .description(schedule.getDescription())
                .estimatedHours(schedule.getEstimatedHours())
                .assignedTo(schedule.getAssignedTo())
                .priority(schedule.getPriority())
                .status(schedule.getStatus())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build();
    }
}
