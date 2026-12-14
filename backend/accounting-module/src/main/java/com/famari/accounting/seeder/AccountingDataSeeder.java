package com.famari.accounting.seeder;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.currency.Currency;
import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.currency.CurrencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.CURRENT_ASSET;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.CURRENT_LIABILITY;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.EQUITY;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.FIXED_ASSET;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.LONG_TERM_LIABILITY;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.OPERATING_EXPENSE;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.OPERATING_REVENUE;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.OTHER_EXPENSE;
import static com.famari.accounting.enums.account.ChartOfAccountAccountSubtype.OTHER_REVENUE;

/**
 * Default chart of accounts and currencies (PHP AccountingSeeder::createChartOfAccounts / createCurrencies).
 * <ul>
 *   <li>Idempotent: an account or currency is only created when its code does not exist yet.</li>
 *   <li>Accounts start with zero opening/current balances (the PHP balances were sample data and would
 *       make the books unbalanced).</li>
 *   <li>Parents follow the code grouping (1110 -> 1100 -> 1000) when the header has the same type and subtype.</li>
 *   <li>The PHP sample bank accounts, employees and tax configurations are not seeded.</li>
 * </ul>
 */
@Slf4j
@Component
@Order(10)
@RequiredArgsConstructor
public class AccountingDataSeeder implements ApplicationRunner {

    private record AccountSeed(String code, String name, ChartOfAccountAccountType type, ChartOfAccountAccountSubtype subtype) {
    }

    private record CurrencySeed(String code, String name, String symbol, boolean base) {
    }

    private static final ChartOfAccountAccountType A = ChartOfAccountAccountType.ASSET;
    private static final ChartOfAccountAccountType L = ChartOfAccountAccountType.LIABILITY;
    private static final ChartOfAccountAccountType Q = ChartOfAccountAccountType.EQUITY;
    private static final ChartOfAccountAccountType R = ChartOfAccountAccountType.REVENUE;
    private static final ChartOfAccountAccountType X = ChartOfAccountAccountType.EXPENSE;

    private static final List<AccountSeed> ACCOUNTS = List.of(
            // Assets
            new AccountSeed("1000", "Current Assets", A, CURRENT_ASSET),
            new AccountSeed("1100", "Cash and Cash Equivalents", A, CURRENT_ASSET),
            new AccountSeed("1110", "Cash in Hand", A, CURRENT_ASSET),
            new AccountSeed("1120", "Bank - Current Account", A, CURRENT_ASSET),
            new AccountSeed("1130", "Bank - Savings Account", A, CURRENT_ASSET),
            new AccountSeed("1200", "Accounts Receivable", A, CURRENT_ASSET),
            new AccountSeed("1210", "Trade Receivables", A, CURRENT_ASSET),
            new AccountSeed("1220", "Other Receivables", A, CURRENT_ASSET),
            new AccountSeed("1300", "Inventory", A, CURRENT_ASSET),
            new AccountSeed("1310", "Fuel Inventory", A, CURRENT_ASSET),
            new AccountSeed("1320", "Spare Parts Inventory", A, CURRENT_ASSET),
            new AccountSeed("1400", "Prepaid Expenses", A, CURRENT_ASSET),
            new AccountSeed("1410", "Prepaid Insurance", A, CURRENT_ASSET),
            new AccountSeed("1420", "Prepaid Rent", A, CURRENT_ASSET),
            new AccountSeed("1500", "Fixed Assets", A, FIXED_ASSET),
            new AccountSeed("1510", "Vehicles", A, FIXED_ASSET),
            new AccountSeed("1520", "Accumulated Depreciation - Vehicles", A, FIXED_ASSET),
            new AccountSeed("1530", "Equipment", A, FIXED_ASSET),
            new AccountSeed("1540", "Accumulated Depreciation - Equipment", A, FIXED_ASSET),
            new AccountSeed("1550", "Buildings", A, FIXED_ASSET),
            new AccountSeed("1560", "Accumulated Depreciation - Buildings", A, FIXED_ASSET),
            // Liabilities
            new AccountSeed("2000", "Current Liabilities", L, CURRENT_LIABILITY),
            new AccountSeed("2100", "Accounts Payable", L, CURRENT_LIABILITY),
            new AccountSeed("2110", "Trade Payables", L, CURRENT_LIABILITY),
            new AccountSeed("2120", "Other Payables", L, CURRENT_LIABILITY),
            new AccountSeed("2200", "Accrued Liabilities", L, CURRENT_LIABILITY),
            new AccountSeed("2210", "Accrued Salaries", L, CURRENT_LIABILITY),
            new AccountSeed("2220", "Accrued Expenses", L, CURRENT_LIABILITY),
            new AccountSeed("2300", "Tax Liabilities", L, CURRENT_LIABILITY),
            new AccountSeed("2310", "VAT Payable", L, CURRENT_LIABILITY),
            new AccountSeed("2320", "Income Tax Payable", L, CURRENT_LIABILITY),
            new AccountSeed("2330", "PAYE Payable", L, CURRENT_LIABILITY),
            new AccountSeed("2400", "Long-term Liabilities", L, LONG_TERM_LIABILITY),
            new AccountSeed("2410", "Vehicle Loans", L, LONG_TERM_LIABILITY),
            new AccountSeed("2420", "Equipment Loans", L, LONG_TERM_LIABILITY),
            // Equity
            new AccountSeed("3000", "Equity", Q, EQUITY),
            new AccountSeed("3100", "Share Capital", Q, EQUITY),
            new AccountSeed("3200", "Retained Earnings", Q, EQUITY),
            new AccountSeed("3300", "Current Year Earnings", Q, EQUITY),
            // Revenue
            new AccountSeed("4000", "Revenue", R, OPERATING_REVENUE),
            new AccountSeed("4100", "Transportation Revenue", R, OPERATING_REVENUE),
            new AccountSeed("4110", "Freight Services", R, OPERATING_REVENUE),
            new AccountSeed("4120", "Passenger Services", R, OPERATING_REVENUE),
            new AccountSeed("4200", "Other Revenue", R, OTHER_REVENUE),
            new AccountSeed("4210", "Interest Income", R, OTHER_REVENUE),
            new AccountSeed("4220", "Rental Income", R, OTHER_REVENUE),
            // Expenses
            new AccountSeed("5000", "Operating Expenses", X, OPERATING_EXPENSE),
            new AccountSeed("5100", "Fuel Costs", X, OPERATING_EXPENSE),
            new AccountSeed("5200", "Maintenance & Repairs", X, OPERATING_EXPENSE),
            new AccountSeed("5300", "Driver Salaries", X, OPERATING_EXPENSE),
            new AccountSeed("5400", "Insurance Expense", X, OPERATING_EXPENSE),
            new AccountSeed("5500", "License & Permits", X, OPERATING_EXPENSE),
            new AccountSeed("5600", "Administrative Expenses", X, OTHER_EXPENSE),
            new AccountSeed("5610", "Office Rent", X, OTHER_EXPENSE),
            new AccountSeed("5620", "Office Supplies", X, OTHER_EXPENSE),
            new AccountSeed("5630", "Utilities", X, OTHER_EXPENSE),
            new AccountSeed("5640", "Communication", X, OTHER_EXPENSE),
            new AccountSeed("5700", "Financial Expenses", X, OTHER_EXPENSE),
            new AccountSeed("5710", "Interest Expense", X, OTHER_EXPENSE),
            new AccountSeed("5720", "Bank Charges", X, OTHER_EXPENSE),
            new AccountSeed("5800", "Depreciation Expense", X, OTHER_EXPENSE),
            new AccountSeed("5810", "Vehicle Depreciation", X, OTHER_EXPENSE),
            new AccountSeed("5820", "Equipment Depreciation", X, OTHER_EXPENSE),
            new AccountSeed("5830", "Building Depreciation", X, OTHER_EXPENSE));

    private static final List<CurrencySeed> CURRENCIES = List.of(
            new CurrencySeed("TZS", "Tanzanian Shilling", "TZS", true),
            new CurrencySeed("USD", "US Dollar", "$", false),
            new CurrencySeed("EUR", "Euro", "€", false));

    private final ChartOfAccountRepository chartOfAccountRepository;
    private final CurrencyRepository currencyRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int accounts = seedAccounts();
        int currencies = seedCurrencies();
        if (accounts > 0 || currencies > 0) {
            log.info("Accounting seed: {} account(s), {} currency(ies) created", accounts, currencies);
        }
    }

    private int seedAccounts() {
        Map<String, ChartOfAccount> byCode = new HashMap<>();
        chartOfAccountRepository.findAll().forEach(a -> byCode.put(a.getAccountCode(), a));
        int created = 0;
        for (AccountSeed seed : ACCOUNTS) {
            if (byCode.containsKey(seed.code())) {
                continue;
            }
            ChartOfAccount account = new ChartOfAccount();
            account.setAccountCode(seed.code());
            account.setAccountName(seed.name());
            account.setAccountType(seed.type());
            account.setAccountSubtype(seed.subtype());
            account.setParentAccount(parentOf(seed, byCode));
            account.setOpeningBalance(BigDecimal.ZERO.setScale(2));
            account.setCurrentBalance(BigDecimal.ZERO.setScale(2));
            account.setIsActive(true);
            account.setIsSystemAccount(false);
            byCode.put(seed.code(), chartOfAccountRepository.save(account));
            created++;
        }
        return created;
    }

    /** 1110 -> 1100, 1100 -> 1000; only when the header has the same type and subtype. */
    private static ChartOfAccount parentOf(AccountSeed seed, Map<String, ChartOfAccount> byCode) {
        String code = seed.code();
        String parentCode = null;
        if (code.length() == 4 && code.charAt(3) != '0') {
            parentCode = code.substring(0, 3) + "0";
        } else if (code.length() == 4 && code.charAt(2) != '0') {
            parentCode = code.substring(0, 2) + "00";
        } else if (code.length() == 4 && code.charAt(1) != '0') {
            parentCode = code.charAt(0) + "000";
        }
        // Fall back to the next level up when the direct header does not exist (e.g. 1110 -> 1100).
        while (parentCode != null && !byCode.containsKey(parentCode)) {
            parentCode = parentCode.endsWith("000") ? null
                    : parentCode.endsWith("00") ? parentCode.charAt(0) + "000"
                    : parentCode.substring(0, 2) + "00";
        }
        if (parentCode == null) {
            return null;
        }
        ChartOfAccount parent = byCode.get(parentCode);
        return parent.getAccountType() == seed.type() && parent.getAccountSubtype() == seed.subtype() ? parent : null;
    }

    private int seedCurrencies() {
        boolean hasBase = currencyRepository.findFirstByIsBaseCurrencyTrue().isPresent();
        int created = 0;
        for (CurrencySeed seed : CURRENCIES) {
            if (currencyRepository.existsByCurrencyCodeIgnoreCase(seed.code())) {
                continue;
            }
            Currency currency = new Currency();
            currency.setCurrencyCode(seed.code());
            currency.setCurrencyName(seed.name());
            currency.setSymbol(seed.symbol());
            currency.setIsBaseCurrency(seed.base() && !hasBase);
            currency.setIsActive(true);
            currencyRepository.save(currency);
            hasBase = hasBase || currency.getIsBaseCurrency();
            created++;
        }
        return created;
    }
}
