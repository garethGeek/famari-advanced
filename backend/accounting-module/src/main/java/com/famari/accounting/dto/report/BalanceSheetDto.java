package com.famari.accounting.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/** PHP AccountingController@balanceSheet (assets, liabilities, equity accounts with their balances). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceSheetDto {

    private LocalDate asOfDate;
    private ReportSectionDto assets;
    private ReportSectionDto liabilities;
    private ReportSectionDto equity;
    /** Revenue - expenses up to the date, shown under equity until the period is closed. */
    private BigDecimal netIncome;
    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
    private BigDecimal totalLiabilitiesAndEquity;
    private BigDecimal difference;
    private boolean balanced;
}
