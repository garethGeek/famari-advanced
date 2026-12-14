package com.famari.finance.dto.revenue;

import com.famari.finance.enums.revenue.RevenueCategory;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filters of the revenue list.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueFilterDto {

    private String search;
    private RevenueCategory category;
    /** OVERDUE also matches pending records older than 30 days (Revenue::scopeOverdue). */
    private RevenuePaymentStatus status;
    private Long customerId;
    private LocalDate dateFrom;
    private LocalDate dateTo;
}
