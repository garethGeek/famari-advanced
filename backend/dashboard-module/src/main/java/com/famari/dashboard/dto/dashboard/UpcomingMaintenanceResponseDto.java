package com.famari.dashboard.dto.dashboard;

import com.famari.dashboard.enums.dashboard.UpcomingMaintenanceSource;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One row of the dashboard "Upcoming Maintenance (next 30 days)" table (PHP getUpcomingMaintenance).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpcomingMaintenanceResponseDto {

    /** Id of the maintenance schedule or maintenance record (see source). */
    private Long id;
    private UpcomingMaintenanceSource source;
    private Long vehicleId;
    private String vehicleRegistration;
    /** Make and model. */
    private String vehicleName;
    private String serviceType;
    private LocalDate dueDate;
    /** Next service date of a schedule; null for maintenance records. */
    private LocalDate nextDate;
    /** NORMAL, HIGH or URGENT (maintenance records are always NORMAL). */
    private String priority;
    /** Whole days from today to dueDate. */
    private long daysUntil;
}
