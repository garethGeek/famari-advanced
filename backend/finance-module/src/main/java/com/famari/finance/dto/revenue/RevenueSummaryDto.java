package com.famari.finance.dto.revenue;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stat cards of the revenue list (PHP FinanceController::revenue).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueSummaryDto {

    /** Sum of total_amount. */
    private BigDecimal totalRevenue;
    /** Sum of amount_due of pending records. */
    private BigDecimal pendingRevenue;
    /** Sum of amount_due of overdue records (Revenue::scopeOverdue). */
    private BigDecimal overdueRevenue;
    /** Sum of total_amount of received records. */
    private BigDecimal receivedRevenue;
    private long totalRecords;
}
