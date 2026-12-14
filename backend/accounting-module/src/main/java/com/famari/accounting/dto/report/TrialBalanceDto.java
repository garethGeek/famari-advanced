package com.famari.accounting.dto.report;

import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** PHP accounting/reports/trial-balance view data. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialBalanceDto {

    private LocalDate asOfDate;
    private ChartOfAccountAccountType accountType;
    private List<TrialBalanceRowDto> rows;
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private BigDecimal difference;
    private boolean balanced;
    private List<AccountTypeSummaryDto> accountTypeSummary;
    private BalanceSheetCheckDto balanceCheck;
}
