package com.famari.finance.dto.income;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stat cards of the income list (PHP FinanceController::income).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeSummaryDto {

    /** Sum of net_amount (cancelled records excluded). */
    private BigDecimal totalIncome;
    /** Sum of amount_due of pending records. */
    private BigDecimal pendingIncome;
    /** Sum of amount_due of overdue records (status overdue, or pending past the due date). */
    private BigDecimal overdueIncome;
    /** Sum of net_amount of fully received records. */
    private BigDecimal receivedIncome;
    private long totalRecords;
}
