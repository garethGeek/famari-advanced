package com.famari.workshop.dto.maintenance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Maintenance record with its vehicle summary and the PHP accessors type_display, is_overdue, days_until_service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRecordResponseDto {

    private Long id;

    private Long vehicleId;
    private String vehicleRegistrationNumber;
    private String vehicleMake;
    private String vehicleModel;
    private Integer vehicleYear;
    private String vehicleType;
    private String vehicleStatus;
    private BigDecimal vehicleCurrentMileage;

    private String type;
    /** Readable type, e.g. "Oil Change", "General Repair" (PHP getTypeDisplayAttribute). */
    private String typeDisplay;
    private String description;
    private LocalDate serviceDate;
    private BigDecimal cost;
    private String serviceProvider;
    private Integer mileage;
    private LocalDate nextServiceDate;

    /** Next service date is before today. */
    private boolean overdue;
    /** Days from today to the next service date (negative when overdue); null when not scheduled. */
    private Long daysUntilService;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
