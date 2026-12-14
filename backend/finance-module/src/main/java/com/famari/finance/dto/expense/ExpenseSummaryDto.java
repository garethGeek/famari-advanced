package com.famari.finance.dto.expense;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stat cards of the expense list (PHP finance/expenses/index) plus totals per category
 * (the "Category Statistics" panel of the expense page).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseSummaryDto {

    /** All-time total. */
    private BigDecimal totalExpenses;
    /** Expenses dated in the current month. */
    private BigDecimal thisMonth;
    /** Total divided by the number of distinct months that have expenses. */
    private BigDecimal averagePerMonth;
    private long totalRecords;
    private List<CategoryTotal> byCategory;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryTotal {
        private String category;
        private String label;
        private BigDecimal total;
        private long count;
    }
}
