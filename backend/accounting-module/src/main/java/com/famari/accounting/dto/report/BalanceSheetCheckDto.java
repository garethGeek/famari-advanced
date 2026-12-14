package com.famari.accounting.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Assets = Liabilities + Equity, where equity includes the not yet closed net income (revenue - expenses). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceSheetCheckDto {

    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
    private BigDecimal netIncome;
    private BigDecimal liabilitiesAndEquity;
    private BigDecimal difference;
    private boolean balanced;
}
