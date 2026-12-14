package com.famari.accounting.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/** PHP AccountingController@incomeStatement (revenue and expense accounts) for a period. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeStatementDto {

    private LocalDate fromDate;
    private LocalDate toDate;
    private ReportSectionDto revenue;
    private ReportSectionDto costOfSales;
    private ReportSectionDto expenses;
    private BigDecimal totalRevenue;
    private BigDecimal totalCostOfSales;
    private BigDecimal grossProfit;
    private BigDecimal totalExpenses;
    private BigDecimal netIncome;
    /** Net income / revenue * 100. */
    private BigDecimal netMargin;
}
