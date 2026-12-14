package com.famari.accounting.serviceimpl.report;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.report.AccountTypeSummaryDto;
import com.famari.accounting.dto.report.AgedReceivablesDto;
import com.famari.accounting.dto.report.BalanceSheetCheckDto;
import com.famari.accounting.dto.report.BalanceSheetDto;
import com.famari.accounting.dto.report.CashFlowAccountDto;
import com.famari.accounting.dto.report.CashFlowDto;
import com.famari.accounting.dto.report.IncomeStatementDto;
import com.famari.accounting.dto.report.ReportLineDto;
import com.famari.accounting.dto.report.ReportSectionDto;
import com.famari.accounting.dto.report.TrialBalanceDto;
import com.famari.accounting.dto.report.TrialBalanceRowDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.accounting.mapper.receivable.CustomerInvoiceMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.journal.AccountMovementView;
import com.famari.accounting.repository.journal.JournalEntryDetailRepository;
import com.famari.accounting.repository.receivable.CustomerInvoiceRepository;
import com.famari.accounting.repository.receivable.ReceivableAgingView;
import com.famari.accounting.service.report.FinancialReportService;
import com.famari.accounting.util.AccountBalanceUtil;
import com.famari.common.exception.BadRequestException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinancialReportServiceImpl implements FinancialReportService {

    private static final List<CustomerInvoiceStatus> CLOSED_INVOICE = List.of(CustomerInvoiceStatus.PAID, CustomerInvoiceStatus.CANCELLED);

    private final ChartOfAccountRepository chartOfAccountRepository;
    private final JournalEntryDetailRepository detailRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final CustomerInvoiceMapper invoiceMapper;

    @Override
    public TrialBalanceDto trialBalance(LocalDate asOfDate, ChartOfAccountAccountType accountType) {
        LocalDate asOf = asOfDate == null ? DateUtil.today() : asOfDate;
        List<ChartOfAccount> accounts = allAccounts();
        Map<Long, BigDecimal> balances = balancesAsOf(accounts, asOf);

        List<TrialBalanceRowDto> rows = new ArrayList<>();
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;
        Map<ChartOfAccountAccountType, BigDecimal> typeTotals = new EnumMap<>(ChartOfAccountAccountType.class);
        Map<ChartOfAccountAccountType, Long> typeCounts = new EnumMap<>(ChartOfAccountAccountType.class);
        for (ChartOfAccount a : accounts) {
            BigDecimal balance = balances.get(a.getId());
            typeTotals.merge(a.getAccountType(), balance, MoneyUtil::add);
            typeCounts.merge(a.getAccountType(), 1L, Long::sum);
            boolean listed = Boolean.TRUE.equals(a.getIsActive()) || balance.signum() != 0;
            if (!listed || (accountType != null && a.getAccountType() != accountType)) {
                continue;
            }
            BigDecimal debit = AccountBalanceUtil.debitColumn(a.getAccountType(), balance);
            BigDecimal credit = AccountBalanceUtil.creditColumn(a.getAccountType(), balance);
            totalDebits = MoneyUtil.add(totalDebits, debit);
            totalCredits = MoneyUtil.add(totalCredits, credit);
            rows.add(TrialBalanceRowDto.builder()
                    .accountId(a.getId())
                    .accountCode(a.getAccountCode())
                    .accountName(a.getAccountName())
                    .accountType(a.getAccountType())
                    .accountSubtype(a.getAccountSubtype())
                    .balance(balance)
                    .debit(debit)
                    .credit(credit)
                    .build());
        }

        List<AccountTypeSummaryDto> summary = new ArrayList<>();
        for (ChartOfAccountAccountType type : ChartOfAccountAccountType.values()) {
            summary.add(AccountTypeSummaryDto.builder()
                    .accountType(type)
                    .total(MoneyUtil.round(typeTotals.getOrDefault(type, BigDecimal.ZERO)))
                    .count(typeCounts.getOrDefault(type, 0L))
                    .build());
        }

        BigDecimal difference = MoneyUtil.subtract(totalDebits, totalCredits);
        return TrialBalanceDto.builder()
                .asOfDate(asOf)
                .accountType(accountType)
                .rows(rows)
                .totalDebits(totalDebits)
                .totalCredits(totalCredits)
                .difference(difference)
                .balanced(difference.signum() == 0)
                .accountTypeSummary(summary)
                .balanceCheck(balanceCheck(typeTotals))
                .build();
    }

    @Override
    public BalanceSheetDto balanceSheet(LocalDate asOfDate) {
        LocalDate asOf = asOfDate == null ? DateUtil.today() : asOfDate;
        List<ChartOfAccount> accounts = allAccounts();
        Map<Long, BigDecimal> balances = balancesAsOf(accounts, asOf);

        ReportSectionDto assets = section("Assets", accounts, balances, a -> a.getAccountType() == ChartOfAccountAccountType.ASSET);
        ReportSectionDto liabilities = section("Liabilities", accounts, balances, a -> a.getAccountType() == ChartOfAccountAccountType.LIABILITY);
        ReportSectionDto equity = section("Equity", accounts, balances, a -> a.getAccountType() == ChartOfAccountAccountType.EQUITY);
        BigDecimal revenue = sum(accounts, balances, a -> a.getAccountType() == ChartOfAccountAccountType.REVENUE);
        BigDecimal expenses = sum(accounts, balances, a -> a.getAccountType() == ChartOfAccountAccountType.EXPENSE);
        BigDecimal netIncome = MoneyUtil.subtract(revenue, expenses);

        BigDecimal liabilitiesAndEquity = MoneyUtil.add(MoneyUtil.add(liabilities.getTotal(), equity.getTotal()), netIncome);
        BigDecimal difference = MoneyUtil.subtract(assets.getTotal(), liabilitiesAndEquity);
        return BalanceSheetDto.builder()
                .asOfDate(asOf)
                .assets(assets)
                .liabilities(liabilities)
                .equity(equity)
                .netIncome(netIncome)
                .totalAssets(assets.getTotal())
                .totalLiabilities(liabilities.getTotal())
                .totalEquity(equity.getTotal())
                .totalLiabilitiesAndEquity(liabilitiesAndEquity)
                .difference(difference)
                .balanced(difference.signum() == 0)
                .build();
    }

    @Override
    public IncomeStatementDto incomeStatement(LocalDate fromDate, LocalDate toDate) {
        LocalDate to = toDate == null ? DateUtil.today() : toDate;
        LocalDate from = fromDate == null ? DateUtil.startOfYear(to) : fromDate;
        requireRange(from, to);
        List<ChartOfAccount> accounts = allAccounts();
        Map<Long, BigDecimal> movement = movementsBetween(accounts, from, to);

        ReportSectionDto revenue = section("Revenue", accounts, movement, a -> a.getAccountType() == ChartOfAccountAccountType.REVENUE);
        ReportSectionDto costOfSales = section("Cost of Sales", accounts, movement, a -> a.getAccountType() == ChartOfAccountAccountType.EXPENSE
                && a.getAccountSubtype() == ChartOfAccountAccountSubtype.COST_OF_GOODS_SOLD);
        ReportSectionDto expenses = section("Operating Expenses", accounts, movement, a -> a.getAccountType() == ChartOfAccountAccountType.EXPENSE
                && a.getAccountSubtype() != ChartOfAccountAccountSubtype.COST_OF_GOODS_SOLD);

        BigDecimal grossProfit = MoneyUtil.subtract(revenue.getTotal(), costOfSales.getTotal());
        BigDecimal netIncome = MoneyUtil.subtract(grossProfit, expenses.getTotal());
        return IncomeStatementDto.builder()
                .fromDate(from)
                .toDate(to)
                .revenue(revenue)
                .costOfSales(costOfSales)
                .expenses(expenses)
                .totalRevenue(revenue.getTotal())
                .totalCostOfSales(costOfSales.getTotal())
                .grossProfit(grossProfit)
                .totalExpenses(MoneyUtil.add(costOfSales.getTotal(), expenses.getTotal()))
                .netIncome(netIncome)
                .netMargin(MoneyUtil.percentage(netIncome, revenue.getTotal()))
                .build();
    }

    @Override
    public CashFlowDto cashFlow(LocalDate fromDate, LocalDate toDate) {
        LocalDate to = toDate == null ? DateUtil.today() : toDate;
        LocalDate from = fromDate == null ? DateUtil.startOfMonth(to) : fromDate;
        requireRange(from, to);

        Set<Long> cashIds = new HashSet<>(bankAccountRepository.findLinkedChartOfAccountIds());
        List<ChartOfAccount> accounts = allAccounts().stream()
                .filter(a -> cashIds.isEmpty()
                        ? a.getAccountSubtype() == ChartOfAccountAccountSubtype.CURRENT_ASSET && isCashLike(a)
                        : cashIds.contains(a.getId()))
                .toList();

        Map<Long, AccountMovementView> before = index(detailRepository.sumByAccountUpTo(AccountingConstants.LEDGER_STATUSES, from.minusDays(1)));
        Map<Long, AccountMovementView> during = index(detailRepository.sumByAccountBetween(AccountingConstants.LEDGER_STATUSES, from, to));

        List<CashFlowAccountDto> rows = new ArrayList<>();
        BigDecimal opening = BigDecimal.ZERO;
        BigDecimal inflows = BigDecimal.ZERO;
        BigDecimal outflows = BigDecimal.ZERO;
        for (ChartOfAccount a : accounts) {
            AccountMovementView pre = before.get(a.getId());
            AccountMovementView mov = during.get(a.getId());
            BigDecimal open = MoneyUtil.add(a.getOpeningBalance(),
                    pre == null ? BigDecimal.ZERO : MoneyUtil.subtract(pre.getDebit(), pre.getCredit()));
            BigDecimal in = mov == null ? BigDecimal.ZERO : MoneyUtil.round(mov.getDebit());
            BigDecimal out = mov == null ? BigDecimal.ZERO : MoneyUtil.round(mov.getCredit());
            BigDecimal net = MoneyUtil.subtract(in, out);
            rows.add(CashFlowAccountDto.builder()
                    .accountId(a.getId())
                    .accountCode(a.getAccountCode())
                    .accountName(a.getAccountName())
                    .openingBalance(open)
                    .inflows(in)
                    .outflows(out)
                    .netChange(net)
                    .closingBalance(MoneyUtil.add(open, net))
                    .build());
            opening = MoneyUtil.add(opening, open);
            inflows = MoneyUtil.add(inflows, in);
            outflows = MoneyUtil.add(outflows, out);
        }
        BigDecimal netChange = MoneyUtil.subtract(inflows, outflows);
        return CashFlowDto.builder()
                .fromDate(from)
                .toDate(to)
                .accounts(rows)
                .openingBalance(opening)
                .totalInflows(inflows)
                .totalOutflows(outflows)
                .netChange(netChange)
                .closingBalance(MoneyUtil.add(opening, netChange))
                .build();
    }

    @Override
    public AgedReceivablesDto agedReceivables(LocalDate asOfDate) {
        LocalDate asOf = asOfDate == null ? DateUtil.today() : asOfDate;
        ReceivableAgingView totals = customerInvoiceRepository.agingTotals(CLOSED_INVOICE,
                asOf.minusDays(30), asOf.minusDays(60), asOf.minusDays(90));
        Specification<CustomerInvoice> open = (root, query, cb) -> cb.and(
                root.get("status").in(CLOSED_INVOICE).not(),
                cb.greaterThan(root.get("amountDue"), BigDecimal.ZERO));
        List<CustomerInvoice> invoices = customerInvoiceRepository
                .findAll(open, Pageable.unpaged(Sort.by("dueDate").ascending().and(Sort.by("id"))))
                .getContent();
        return AgedReceivablesDto.builder()
                .asOfDate(asOf)
                .current(MoneyUtil.round(totals.getCurrentAmount()))
                .days31To60(MoneyUtil.round(totals.getDays31To60()))
                .days61To90(MoneyUtil.round(totals.getDays61To90()))
                .over90(MoneyUtil.round(totals.getOver90()))
                .total(MoneyUtil.round(totals.getTotalOutstanding()))
                .invoices(invoices.stream().map(i -> invoiceMapper.toListDto(i, asOf)).toList())
                .build();
    }

    // ---------------------------------------------------------------- helpers

    private List<ChartOfAccount> allAccounts() {
        return chartOfAccountRepository.findAll(Sort.by("accountCode"));
    }

    /** opening_balance + normal-balance effect of the ledger lines dated on or before asOf. */
    private Map<Long, BigDecimal> balancesAsOf(List<ChartOfAccount> accounts, LocalDate asOf) {
        Map<Long, AccountMovementView> movements = index(detailRepository.sumByAccountUpTo(AccountingConstants.LEDGER_STATUSES, asOf));
        Map<Long, BigDecimal> balances = new HashMap<>();
        for (ChartOfAccount a : accounts) {
            AccountMovementView m = movements.get(a.getId());
            BigDecimal effect = m == null ? BigDecimal.ZERO
                    : AccountBalanceUtil.balanceEffect(a.getAccountType(), m.getDebit(), m.getCredit());
            balances.put(a.getId(), MoneyUtil.add(a.getOpeningBalance(), effect));
        }
        return balances;
    }

    /** Normal-balance effect of the ledger lines dated between from and to (period amounts, no opening balance). */
    private Map<Long, BigDecimal> movementsBetween(List<ChartOfAccount> accounts, LocalDate from, LocalDate to) {
        Map<Long, AccountMovementView> movements = index(detailRepository.sumByAccountBetween(AccountingConstants.LEDGER_STATUSES, from, to));
        Map<Long, BigDecimal> result = new HashMap<>();
        for (ChartOfAccount a : accounts) {
            AccountMovementView m = movements.get(a.getId());
            result.put(a.getId(), m == null ? MoneyUtil.round(BigDecimal.ZERO)
                    : AccountBalanceUtil.balanceEffect(a.getAccountType(), m.getDebit(), m.getCredit()));
        }
        return result;
    }

    private static Map<Long, AccountMovementView> index(List<AccountMovementView> views) {
        Map<Long, AccountMovementView> map = new HashMap<>();
        views.forEach(v -> map.put(v.getAccountId(), v));
        return map;
    }

    /** Accounts matching the filter with a non-zero amount; the total covers all of them. */
    private static ReportSectionDto section(String title, List<ChartOfAccount> accounts, Map<Long, BigDecimal> amounts,
                                            Predicate<ChartOfAccount> filter) {
        List<ReportLineDto> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ChartOfAccount a : accounts) {
            if (!filter.test(a)) {
                continue;
            }
            BigDecimal amount = MoneyUtil.round(amounts.getOrDefault(a.getId(), BigDecimal.ZERO));
            total = MoneyUtil.add(total, amount);
            if (amount.signum() != 0) {
                lines.add(ReportLineDto.builder()
                        .accountId(a.getId())
                        .accountCode(a.getAccountCode())
                        .accountName(a.getAccountName())
                        .accountSubtype(a.getAccountSubtype())
                        .amount(amount)
                        .build());
            }
        }
        return ReportSectionDto.builder().title(title).lines(lines).total(MoneyUtil.round(total)).build();
    }

    private static BigDecimal sum(List<ChartOfAccount> accounts, Map<Long, BigDecimal> amounts, Predicate<ChartOfAccount> filter) {
        return accounts.stream().filter(filter)
                .map(a -> amounts.getOrDefault(a.getId(), BigDecimal.ZERO))
                .reduce(MoneyUtil.round(BigDecimal.ZERO), MoneyUtil::add);
    }

    /** Assets = liabilities + equity + (revenue - expenses), the check under the PHP trial balance. */
    private static BalanceSheetCheckDto balanceCheck(Map<ChartOfAccountAccountType, BigDecimal> totals) {
        BigDecimal assets = MoneyUtil.round(totals.getOrDefault(ChartOfAccountAccountType.ASSET, BigDecimal.ZERO));
        BigDecimal liabilities = MoneyUtil.round(totals.getOrDefault(ChartOfAccountAccountType.LIABILITY, BigDecimal.ZERO));
        BigDecimal equity = MoneyUtil.round(totals.getOrDefault(ChartOfAccountAccountType.EQUITY, BigDecimal.ZERO));
        BigDecimal netIncome = MoneyUtil.subtract(
                totals.getOrDefault(ChartOfAccountAccountType.REVENUE, BigDecimal.ZERO),
                totals.getOrDefault(ChartOfAccountAccountType.EXPENSE, BigDecimal.ZERO));
        BigDecimal liabilitiesAndEquity = MoneyUtil.add(MoneyUtil.add(liabilities, equity), netIncome);
        BigDecimal difference = MoneyUtil.subtract(assets, liabilitiesAndEquity);
        return BalanceSheetCheckDto.builder()
                .totalAssets(assets)
                .totalLiabilities(liabilities)
                .totalEquity(equity)
                .netIncome(netIncome)
                .liabilitiesAndEquity(liabilitiesAndEquity)
                .difference(difference)
                .balanced(difference.signum() == 0)
                .build();
    }

    /** Fallback when no bank account is linked yet: current-asset accounts named cash/bank/mobile money. */
    private static boolean isCashLike(ChartOfAccount a) {
        String name = a.getAccountName() == null ? "" : a.getAccountName().toLowerCase();
        return name.contains("cash") || name.contains("bank") || name.contains("m-pesa") || name.contains("mobile money");
    }

    private static void requireRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BadRequestException("The start date must be on or before the end date.");
        }
    }
}
