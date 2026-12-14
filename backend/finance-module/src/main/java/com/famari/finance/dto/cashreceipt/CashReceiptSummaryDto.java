package com.famari.finance.dto.cashreceipt;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stat cards of the cash receipt list (PHP finance/cash-receipts/index: today, this month, pending, total).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashReceiptSummaryDto {

    /** Amount of today's receipts (cancelled excluded). */
    private BigDecimal todayTotal;
    /** Amount of this month's receipts (cancelled excluded). */
    private BigDecimal monthTotal;
    private long pendingCount;
    private long totalReceipts;
}
