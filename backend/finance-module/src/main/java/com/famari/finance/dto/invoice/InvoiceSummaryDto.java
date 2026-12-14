package com.famari.finance.dto.invoice;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stat cards of the invoice list (PHP FinanceController::invoices).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceSummaryDto {

    /** Sum of total_amount (cancelled invoices excluded). */
    private BigDecimal totalInvoiced;
    /** Sum of amount_due of pending invoices. */
    private BigDecimal pendingAmount;
    /** Sum of amount_due of overdue invoices (status overdue, or pending/partial past the due date). */
    private BigDecimal overdueAmount;
    /** Sum of total_amount of paid invoices. */
    private BigDecimal paidAmount;
    private long totalInvoices;
}
