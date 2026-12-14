package com.famari.accounting.serviceimpl.dashboard;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.dashboard.AccountingDashboardDto;
import com.famari.accounting.dto.dashboard.RecentActivityDto;
import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.CustomerPayment;
import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.enums.payable.SupplierBillStatus;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.accounting.repository.account.AccountTypeTotalView;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.asset.FixedAssetRepository;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.journal.JournalEntryDetailRepository;
import com.famari.accounting.repository.journal.JournalEntryRepository;
import com.famari.accounting.repository.payable.SupplierBillRepository;
import com.famari.accounting.repository.receivable.CustomerInvoiceRepository;
import com.famari.accounting.repository.receivable.CustomerPaymentRepository;
import com.famari.accounting.service.dashboard.AccountingDashboardService;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountingDashboardServiceImpl implements AccountingDashboardService {

    private static final int RECENT_ACTIVITY_SIZE = 6;

    private final ChartOfAccountRepository chartOfAccountRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final JournalEntryDetailRepository detailRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final CustomerPaymentRepository customerPaymentRepository;
    private final SupplierBillRepository supplierBillRepository;
    private final BankAccountRepository bankAccountRepository;
    private final FixedAssetRepository fixedAssetRepository;

    @Override
    public AccountingDashboardDto dashboard() {
        LocalDate today = DateUtil.today();
        LocalDate monthStart = DateUtil.startOfMonth(today);
        LocalDate monthEnd = DateUtil.endOfMonth(today);

        Map<ChartOfAccountAccountType, BigDecimal> byType = new EnumMap<>(ChartOfAccountAccountType.class);
        long totalAccounts = 0;
        for (AccountTypeTotalView v : chartOfAccountRepository.sumBalancesByType()) {
            byType.put(v.getAccountType(), MoneyUtil.round(v.getTotal()));
            totalAccounts += v.getAccountCount();
        }
        BigDecimal totalAssets = byType.getOrDefault(ChartOfAccountAccountType.ASSET, MoneyUtil.round(BigDecimal.ZERO));
        BigDecimal totalLiabilities = byType.getOrDefault(ChartOfAccountAccountType.LIABILITY, MoneyUtil.round(BigDecimal.ZERO));
        BigDecimal totalEquity = byType.getOrDefault(ChartOfAccountAccountType.EQUITY, MoneyUtil.round(BigDecimal.ZERO));

        // Posted revenue (credits - debits) and expenses (debits - credits) of the current month.
        BigDecimal monthlyRevenue = MoneyUtil.round(detailRepository.sumCreditMinusDebitByTypeBetween(
                AccountingConstants.LEDGER_STATUSES, ChartOfAccountAccountType.REVENUE, monthStart, monthEnd));
        BigDecimal monthlyExpenses = MoneyUtil.round(detailRepository.sumCreditMinusDebitByTypeBetween(
                AccountingConstants.LEDGER_STATUSES, ChartOfAccountAccountType.EXPENSE, monthStart, monthEnd)).negate();

        BigDecimal currentAssets = MoneyUtil.round(chartOfAccountRepository.sumBalanceBySubtype(ChartOfAccountAccountSubtype.CURRENT_ASSET));
        BigDecimal currentLiabilities = MoneyUtil.round(chartOfAccountRepository.sumBalanceBySubtype(ChartOfAccountAccountSubtype.CURRENT_LIABILITY));
        BigDecimal totalCash = MoneyUtil.round(bankAccountRepository.sumCurrentBalance());

        return AccountingDashboardDto.builder()
                .totalAssets(totalAssets)
                .totalLiabilities(totalLiabilities)
                .totalEquity(totalEquity)
                .monthStart(monthStart)
                .monthlyRevenue(monthlyRevenue)
                .monthlyExpenses(monthlyExpenses)
                .totalAccounts(totalAccounts)
                .totalJournalEntries(journalEntryRepository.count())
                .totalReceivables(MoneyUtil.round(customerInvoiceRepository.sumAmountDueExcluding(
                        List.of(CustomerInvoiceStatus.PAID, CustomerInvoiceStatus.CANCELLED))))
                .totalPayables(MoneyUtil.round(supplierBillRepository.sumOutstandingExcluding(
                        List.of(SupplierBillStatus.PAID, SupplierBillStatus.CANCELLED))))
                .bankAccountsCount(bankAccountRepository.countByIsActiveTrue())
                .totalCash(totalCash)
                .totalFixedAssets(MoneyUtil.round(fixedAssetRepository.sumCurrentValue()))
                .currentRatio(ratio(currentAssets, currentLiabilities))
                // PHP: cash / monthly expenses * 30 days of cover.
                .cashPositionDays(monthlyExpenses.signum() > 0
                        ? totalCash.multiply(BigDecimal.valueOf(30)).divide(monthlyExpenses, 1, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO)
                .debtToEquityRatio(ratio(totalLiabilities, totalEquity))
                .profitMargin(monthlyRevenue.signum() > 0
                        ? MoneyUtil.percentage(MoneyUtil.subtract(monthlyRevenue, monthlyExpenses), monthlyRevenue)
                        : MoneyUtil.round(BigDecimal.ZERO))
                .recentActivity(recentActivity())
                .build();
    }

    private static BigDecimal ratio(BigDecimal numerator, BigDecimal denominator) {
        return denominator.signum() > 0 ? numerator.divide(denominator, 2, RoundingMode.HALF_UP) : MoneyUtil.round(BigDecimal.ZERO);
    }

    /** Latest journal entries, customer payments and invoices, newest first (PHP showed mock rows). */
    private List<RecentActivityDto> recentActivity() {
        List<RecentActivityDto> items = new ArrayList<>();
        for (JournalEntry e : journalEntryRepository.findTop5ByOrderByTransactionDateDescIdDesc()) {
            items.add(RecentActivityDto.builder()
                    .type("journal")
                    .referenceId(e.getId())
                    .date(e.getTransactionDate())
                    .description(e.getDescription())
                    .details("Entry #" + e.getJournalNumber() + " (" + e.getStatus().name().toLowerCase() + ")")
                    .amount(e.getTotalDebit())
                    .build());
        }
        for (CustomerPayment p : customerPaymentRepository.findTop5ByOrderByPaymentDateDescIdDesc()) {
            items.add(RecentActivityDto.builder()
                    .type("payment")
                    .referenceId(p.getId())
                    .date(p.getPaymentDate())
                    .description("Customer Payment Received")
                    .details(p.getCustomerInvoice() != null ? p.getCustomerInvoice().getInvoiceNumber()
                            : p.getCustomer() != null ? p.getCustomer().getName() : p.getPaymentNumber())
                    .amount(p.getAmount())
                    .build());
        }
        for (CustomerInvoice i : customerInvoiceRepository.findTop5ByOrderByInvoiceDateDescIdDesc()) {
            items.add(RecentActivityDto.builder()
                    .type("invoice")
                    .referenceId(i.getId())
                    .date(i.getInvoiceDate())
                    .description("Invoice " + i.getInvoiceNumber())
                    .details(i.getCustomer() != null ? "Customer: " + i.getCustomer().getName() : null)
                    .amount(i.getTotalAmount())
                    .build());
        }
        return items.stream()
                .sorted(Comparator.comparing(RecentActivityDto::getDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(RECENT_ACTIVITY_SIZE)
                .toList();
    }
}
