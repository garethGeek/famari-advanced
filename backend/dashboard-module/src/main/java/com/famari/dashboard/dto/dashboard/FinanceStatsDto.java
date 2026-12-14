package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Revenue, expenses and profit (PHP stats: today_revenue, monthly_revenue, monthly_expenses, today_expenses, monthly_profit, profit_margin, revenue_per_vehicle).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinanceStatsDto {

    private String currency;
    private BigDecimal todayRevenue;
    private BigDecimal monthlyRevenue;
    private RevenueBreakdownDto todayRevenueBreakdown;
    private RevenueBreakdownDto monthlyRevenueBreakdown;
    /** Expenses dated today. */
    private BigDecimal todayExpenses;
    /** Expenses dated this month. */
    private BigDecimal monthlyOperatingExpenses;
    /** Supplier bills dated this month (cancelled excluded). */
    private BigDecimal monthlySupplierBills;
    /** monthlyOperatingExpenses + monthlySupplierBills. */
    private BigDecimal monthlyExpenses;
    /** monthlyRevenue - monthlyExpenses. */
    private BigDecimal monthlyProfit;
    /** monthlyProfit / monthlyRevenue * 100 (0 when there is no revenue). */
    private BigDecimal profitMargin;
    /** monthlyRevenue / totalVehicles. */
    private BigDecimal revenuePerVehicle;
}
