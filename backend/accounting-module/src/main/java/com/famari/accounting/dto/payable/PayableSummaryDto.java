package com.famari.accounting.dto.payable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** PHP accounts-payable cards and payment summary (the PHP view hard-coded "this month paid" and "due this week"). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayableSummaryDto {

    private BigDecimal totalOutstanding;
    private long totalBills;
    private BigDecimal overdueAmount;
    private long overdueCount;
    private BigDecimal thisMonthPaid;
    private BigDecimal dueThisWeekAmount;
    private long dueThisWeekCount;
}
