package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Revenue of one period by source (PHP adds all five sources together).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueBreakdownDto {

    /** total_cost of completed trips created in the period. */
    private BigDecimal trips;
    /** Customer invoices dated in the period (cancelled excluded). */
    private BigDecimal invoices;
    /** Customer payments dated in the period. */
    private BigDecimal customerPayments;
    /** Cash receipts dated in the period (cancelled excluded). */
    private BigDecimal cashReceipts;
    /** Income net amount dated in the period (cancelled excluded). */
    private BigDecimal income;
    /** Sum of the five sources. */
    private BigDecimal total;
}
