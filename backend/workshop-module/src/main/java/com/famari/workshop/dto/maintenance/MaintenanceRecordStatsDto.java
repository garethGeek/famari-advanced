package com.famari.workshop.dto.maintenance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Summary cards of the maintenance list (PHP workshop/maintenance/index), computed over all records.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRecordStatsDto {

    private long totalRecords;
    private BigDecimal totalCost;
    /** Records with a service date in the current month. */
    private long thisMonth;
    /** Next service due between today and today + 30 days. */
    private long upcoming;
    /** Next service date already passed. */
    private long overdue;
}
