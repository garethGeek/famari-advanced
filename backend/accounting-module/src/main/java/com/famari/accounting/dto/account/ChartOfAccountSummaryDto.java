package com.famari.accounting.dto.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Totals of current balances per account type (PHP chart-of-accounts summary cards). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChartOfAccountSummaryDto {

    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpenses;
    private long totalAccounts;
}
