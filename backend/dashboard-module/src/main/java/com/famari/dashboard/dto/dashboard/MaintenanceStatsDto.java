package com.famari.dashboard.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Workshop figures (PHP stats: maintenance_due, pending_maintenance, in_progress_maintenance).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceStatsDto {

    /** Vehicles whose insurance, fitness or registration expires within alertWindowDays (or already expired). */
    private long vehiclesDue;
    private int alertWindowDays;
    /** Maintenance requests with status PENDING. */
    private long pendingRequests;
    /** Maintenance requests with status IN_PROGRESS. */
    private long inProgressRequests;
}
