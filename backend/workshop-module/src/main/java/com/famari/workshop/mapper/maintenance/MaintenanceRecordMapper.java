package com.famari.workshop.mapper.maintenance;

import com.famari.common.util.DateUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.workshop.dto.maintenance.MaintenanceRecordResponseDto;
import com.famari.workshop.entity.maintenance.MaintenanceRecord;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

/**
 * MaintenanceRecord -> DTO. Call inside a transaction (vehicle is lazy) or with the vehicle fetched.
 */
@Component
public class MaintenanceRecordMapper {

    /** Labels of PHP MaintenanceRecord::getTypeDisplayAttribute; other types are humanized. */
    private static final Map<String, String> TYPE_LABELS = Map.of(
            "oil_change", "Oil Change",
            "tire_replacement", "Tire Replacement",
            "brake_service", "Brake Service",
            "engine_service", "Engine Service",
            "transmission_service", "Transmission Service",
            "inspection", "Inspection",
            "repair", "General Repair",
            "emergency", "Emergency Repair");

    public MaintenanceRecordResponseDto toDto(MaintenanceRecord record) {
        Vehicle vehicle = record.getVehicle();
        LocalDate today = DateUtil.today();
        LocalDate next = record.getNextServiceDate();
        return MaintenanceRecordResponseDto.builder()
                .id(record.getId())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleMake(vehicle == null ? null : vehicle.getMake())
                .vehicleModel(vehicle == null ? null : vehicle.getModel())
                .vehicleYear(vehicle == null ? null : vehicle.getYear())
                .vehicleType(vehicle == null || vehicle.getType() == null ? null : vehicle.getType().name())
                .vehicleStatus(vehicle == null || vehicle.getStatus() == null ? null : vehicle.getStatus().name())
                .vehicleCurrentMileage(vehicle == null ? null : vehicle.getCurrentMileage())
                .type(record.getType())
                .typeDisplay(typeDisplay(record.getType()))
                .description(record.getDescription())
                .serviceDate(record.getServiceDate())
                .cost(record.getCost())
                .serviceProvider(record.getServiceProvider())
                .mileage(record.getMileage())
                .nextServiceDate(next)
                .overdue(next != null && next.isBefore(today))
                .daysUntilService(next == null ? null : DateUtil.daysBetween(today, next))
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }

    public static String typeDisplay(String type) {
        if (StringUtil.isBlank(type)) {
            return type;
        }
        return TYPE_LABELS.getOrDefault(type, StringUtil.humanize(type));
    }
}
