package com.famari.accounting.dto.budget;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** PHP budgeting index cards. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetSummaryDto {

    private long totalBudgets;
    private long activeBudgets;
    private long thisYearBudgets;
    private BigDecimal totalBudgetedAmount;
}
