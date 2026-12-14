package com.famari.accounting.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** PHP AccountingController@dashboard. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountingDashboardDto {

    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
    private LocalDate monthStart;
    private BigDecimal monthlyRevenue;
    private BigDecimal monthlyExpenses;
    private long totalAccounts;
    private long totalJournalEntries;
    private BigDecimal totalReceivables;
    private BigDecimal totalPayables;
    private long bankAccountsCount;
    private BigDecimal totalCash;
    private BigDecimal totalFixedAssets;
    private BigDecimal currentRatio;
    private BigDecimal cashPositionDays;
    private BigDecimal debtToEquityRatio;
    private BigDecimal profitMargin;
    private List<RecentActivityDto> recentActivity;
}
