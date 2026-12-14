package com.famari.accounting.controller.report;

import com.famari.accounting.dto.report.AgedReceivablesDto;
import com.famari.accounting.dto.report.BalanceSheetDto;
import com.famari.accounting.dto.report.CashFlowDto;
import com.famari.accounting.dto.report.IncomeStatementDto;
import com.famari.accounting.dto.report.TrialBalanceDto;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.service.report.FinancialReportService;
import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Financial reports (PHP AccountingController@trialBalance, @balanceSheet, @incomeStatement, @cashFlow,
 * @agingReport; routes accounting.trial-balance, accounting.reports.*, accounting.accounts-receivable.aging-report).
 */
@Tag(name = "Accounting - Reports")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/reports")
public class FinancialReportController {

    private final FinancialReportService reportService;

    @Operation(summary = "Trial balance as of a date, optional account type filter")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/trial-balance")
    public Response<TrialBalanceDto> trialBalance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) ChartOfAccountAccountType accountType) {
        return Response.success(reportService.trialBalance(asOfDate, accountType));
    }

    @Operation(summary = "Balance sheet as of a date")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/balance-sheet")
    public Response<BalanceSheetDto> balanceSheet(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate) {
        return Response.success(reportService.balanceSheet(asOfDate));
    }

    @Operation(summary = "Income statement for a period (default: year to date)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/income-statement")
    public Response<IncomeStatementDto> incomeStatement(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Response.success(reportService.incomeStatement(from, to));
    }

    @Operation(summary = "Cash flow of the cash/bank ledger accounts for a period (default: this month)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/cash-flow")
    public Response<CashFlowDto> cashFlow(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Response.success(reportService.cashFlow(from, to));
    }

    @Operation(summary = "Aged receivables (open invoices by days overdue)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/aged-receivables")
    public Response<AgedReceivablesDto> agedReceivables(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate) {
        return Response.success(reportService.agedReceivables(asOfDate));
    }
}
