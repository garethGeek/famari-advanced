package com.famari.fuel.dto.record;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Summary cards of the PHP fuel records page (all records).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelRecordSummaryDto {

    /** All-time total cost (TZS). */
    private long totalCost;
    /** All-time liters. */
    private long totalLiters;
    /** Total cost since the first day of the current month. */
    private long monthlyTotal;
    /** First day of the current month (label of the "This Month" card). */
    private LocalDate monthStart;
    /** Average price per liter over all records (TZS, 2 decimals). */
    private BigDecimal averagePricePerLiter;
    private long totalRecords;
}
