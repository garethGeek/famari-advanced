package com.famari.accounting.service.report;

import com.famari.accounting.dto.report.AgedReceivablesDto;
import com.famari.accounting.dto.report.BalanceSheetDto;
import com.famari.accounting.dto.report.CashFlowDto;
import com.famari.accounting.dto.report.IncomeStatementDto;
import com.famari.accounting.dto.report.TrialBalanceDto;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;

import java.time.LocalDate;

/**
 * Financial reports (PHP AccountingController@trialBalance, @balanceSheet, @incomeStatement,
 * @cashFlowStatement, @agingReport). Balances are rebuilt from opening balances plus posted journal lines.
 */
public interface FinancialReportService {

    TrialBalanceDto trialBalance(LocalDate asOfDate, ChartOfAccountAccountType accountType);

    BalanceSheetDto balanceSheet(LocalDate asOfDate);

    IncomeStatementDto incomeStatement(LocalDate fromDate, LocalDate toDate);

    CashFlowDto cashFlow(LocalDate fromDate, LocalDate toDate);

    AgedReceivablesDto agedReceivables(LocalDate asOfDate);
}
