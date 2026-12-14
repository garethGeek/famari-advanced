package com.famari.accounting.serviceimpl.bank;

import com.famari.accounting.dto.bank.BankAccountRequestDto;
import com.famari.accounting.dto.bank.BankAccountResponseDto;
import com.famari.accounting.dto.bank.BankCashOverviewDto;
import com.famari.accounting.dto.bank.CashInflowsDto;
import com.famari.accounting.dto.bank.CashOutflowsDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.enums.bank.BankAccountAccountType;
import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import com.famari.accounting.mapper.bank.BankAccountMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.bank.BankReconciliationRepository;
import com.famari.accounting.repository.bank.BankTransactionRepository;
import com.famari.accounting.repository.currency.CurrencyRepository;
import com.famari.accounting.repository.payable.SupplierPaymentRepository;
import com.famari.accounting.repository.receivable.CustomerPaymentRepository;
import com.famari.accounting.service.bank.BankAccountService;
import com.famari.accounting.service.bank.BankTransactionService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankAccountServiceImpl implements BankAccountService {

    private static final int RECENT_TRANSACTIONS = 10;
    private static final List<BankTransactionTransactionType> IN_TYPES =
            List.of(BankTransactionTransactionType.DEPOSIT, BankTransactionTransactionType.TRANSFER_IN);
    private static final List<BankTransactionTransactionType> OUT_TYPES =
            List.of(BankTransactionTransactionType.WITHDRAWAL, BankTransactionTransactionType.TRANSFER_OUT);

    private final BankAccountRepository bankAccountRepository;
    private final BankTransactionRepository transactionRepository;
    private final BankReconciliationRepository reconciliationRepository;
    private final CustomerPaymentRepository customerPaymentRepository;
    private final SupplierPaymentRepository supplierPaymentRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final CurrencyRepository currencyRepository;
    private final BankTransactionService transactionService;
    private final BankAccountMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<BankAccountResponseDto> search(String search, BankAccountAccountType accountType, Boolean isActive, String currency,
                                               Pageable pageable) {
        Specification<BankAccount> spec = Specification
                .where(SpecificationUtil.<BankAccount>search(search, "accountName", "accountNumber", "bankName", "branch"))
                .and(SpecificationUtil.equal("accountType", accountType))
                .and(SpecificationUtil.equal("isActive", isActive))
                .and(SpecificationUtil.equal("currency", StringUtil.hasText(currency) ? currency.trim().toUpperCase() : null));
        return bankAccountRepository.findAll(spec, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(boolean activeOnly) {
        Specification<BankAccount> spec = Specification.where(activeOnly ? SpecificationUtil.equal("isActive", true) : null);
        return bankAccountRepository.findAll(spec, Sort.by("bankName", "accountName")).stream().map(mapper::toLookup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BankCashOverviewDto overview(Long bankAccountId) {
        LocalDate today = DateUtil.today();
        LocalDate monthStart = DateUtil.startOfMonth(today);
        LocalDate monthEnd = DateUtil.endOfMonth(today);
        List<BankAccountResponseDto> accounts = bankAccountRepository.findByIsActiveTrueOrderByAccountNameAsc()
                .stream().map(mapper::toDto).toList();
        BigDecimal totalBalance = accounts.stream().map(BankAccountResponseDto::getCurrentBalance)
                .reduce(MoneyUtil.round(BigDecimal.ZERO), MoneyUtil::add);

        BigDecimal customerPayments = MoneyUtil.round(customerPaymentRepository.sumAmountBetween(monthStart, monthEnd));
        BigDecimal otherIncome = MoneyUtil.round(transactionRepository.sumByTypesBetween(IN_TYPES, monthStart, monthEnd));
        BigDecimal supplierPayments = MoneyUtil.round(supplierPaymentRepository.sumAmountBetween(monthStart, monthEnd));
        BigDecimal operatingExpenses = MoneyUtil.round(transactionRepository.sumByTypesBetween(OUT_TYPES, monthStart, monthEnd));

        return BankCashOverviewDto.builder()
                .bankAccounts(accounts)
                .totalBalance(totalBalance)
                .recentTransactions(transactionService.recent(bankAccountId, RECENT_TRANSACTIONS))
                .monthStart(monthStart)
                .monthEnd(monthEnd)
                .monthlyInflows(CashInflowsDto.builder()
                        .customerPayments(customerPayments)
                        .otherIncome(otherIncome)
                        .total(MoneyUtil.add(customerPayments, otherIncome))
                        .build())
                .monthlyOutflows(CashOutflowsDto.builder()
                        .supplierPayments(supplierPayments)
                        .operatingExpenses(operatingExpenses)
                        .total(MoneyUtil.add(supplierPayments, operatingExpenses))
                        .build())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponseDto getById(Long id) {
        return mapper.toDto(find(id));
    }

    @Override
    @Transactional
    public BankAccountResponseDto create(BankAccountRequestDto request) {
        String number = request.getAccountNumber().trim();
        String bankName = request.getBankName().trim();
        if (bankAccountRepository.existsByAccountNumberIgnoreCaseAndBankNameIgnoreCase(number, bankName)) {
            throw new DuplicateResourceException("Bank account " + number + " at " + bankName + " already exists.");
        }
        BankAccount account = new BankAccount();
        apply(account, request);
        BigDecimal opening = MoneyUtil.round(MoneyUtil.zeroIfNull(request.getOpeningBalance()));
        account.setOpeningBalance(opening);
        account.setCurrentBalance(opening);
        bankAccountRepository.save(account);
        if (Boolean.TRUE.equals(account.getIsDefault())) {
            bankAccountRepository.clearDefaultForCurrency(account.getCurrency(), account.getId());
        }
        auditTrail.log("bank_account.created", "BankAccount", account.getId(),
                Map.of("account_name", account.getAccountName(), "bank_name", account.getBankName()));
        return mapper.toDto(account);
    }

    @Override
    @Transactional
    public BankAccountResponseDto update(Long id, BankAccountRequestDto request) {
        BankAccount account = bankAccountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account", id));
        String number = request.getAccountNumber().trim();
        String bankName = request.getBankName().trim();
        if (bankAccountRepository.existsByAccountNumberIgnoreCaseAndBankNameIgnoreCaseAndIdNot(number, bankName, id)) {
            throw new DuplicateResourceException("Bank account " + number + " at " + bankName + " already exists.");
        }
        apply(account, request);
        if (request.getOpeningBalance() != null) {
            // Changing the opening balance shifts the current balance by the same amount.
            BigDecimal newOpening = MoneyUtil.round(request.getOpeningBalance());
            BigDecimal delta = MoneyUtil.subtract(newOpening, account.getOpeningBalance());
            account.setOpeningBalance(newOpening);
            account.setCurrentBalance(MoneyUtil.add(account.getCurrentBalance(), delta));
        }
        bankAccountRepository.save(account);
        if (Boolean.TRUE.equals(account.getIsDefault())) {
            bankAccountRepository.clearDefaultForCurrency(account.getCurrency(), account.getId());
        }
        auditTrail.log("bank_account.updated", "BankAccount", id, Map.of("account_name", account.getAccountName()));
        return mapper.toDto(account);
    }

    @Override
    @Transactional
    public BankAccountResponseDto setDefault(Long id) {
        BankAccount account = bankAccountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account", id));
        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new InvalidStateException("An inactive account cannot be the default account.");
        }
        account.setIsDefault(true);
        bankAccountRepository.save(account);
        bankAccountRepository.clearDefaultForCurrency(account.getCurrency(), id);
        auditTrail.log("bank_account.set_default", "BankAccount", id, Map.of("currency", account.getCurrency()));
        return mapper.toDto(find(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        BankAccount account = bankAccountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account", id));
        if (transactionRepository.existsByBankAccountId(id) || reconciliationRepository.existsByBankAccountId(id)
                || customerPaymentRepository.existsByBankAccountId(id) || supplierPaymentRepository.existsByBankAccountId(id)) {
            throw new DataInUseException("Bank account " + account.getAccountName()
                    + " has transactions, payments or reconciliations; deactivate it instead.");
        }
        bankAccountRepository.delete(account);
        bankAccountRepository.flush();
        auditTrail.log("bank_account.deleted", "BankAccount", id, Map.of("account_name", account.getAccountName()));
    }

    private BankAccount find(Long id) {
        return bankAccountRepository.findWithAccountById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account", id));
    }

    private void apply(BankAccount account, BankAccountRequestDto request) {
        ChartOfAccount ledger = chartOfAccountRepository.findById(request.getChartOfAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", request.getChartOfAccountId()));
        if (ledger.getAccountType() != ChartOfAccountAccountType.ASSET && request.getAccountType() != BankAccountAccountType.LOAN) {
            throw new BadRequestException("The ledger account of a bank account must be an asset account.");
        }
        if (!Boolean.TRUE.equals(ledger.getIsActive())) {
            throw new BadRequestException("Account " + ledger.getAccountCode() + " is inactive.");
        }
        account.setAccountName(request.getAccountName().trim());
        account.setAccountNumber(request.getAccountNumber().trim());
        account.setAccountHolderName(StringUtil.trimToNull(request.getAccountHolderName()));
        account.setSwiftCode(StringUtil.trimToNull(request.getSwiftCode()));
        account.setBankName(request.getBankName().trim());
        account.setBranch(StringUtil.trimToNull(request.getBranch()));
        account.setAccountType(request.getAccountType());
        account.setChartOfAccount(ledger);
        account.setCurrency(StringUtil.hasText(request.getCurrency()) ? request.getCurrency().trim().toUpperCase()
                : currencyRepository.findFirstByIsBaseCurrencyTrue().map(c -> c.getCurrencyCode()).orElse("TZS"));
        account.setIsActive(request.getIsActive() == null || request.getIsActive());
        account.setIsDefault(Boolean.TRUE.equals(request.getIsDefault()) && Boolean.TRUE.equals(account.getIsActive()));
        account.setNotes(StringUtil.trimToNull(request.getNotes()));
        account.setDescription(StringUtil.trimToNull(request.getDescription()));
    }
}
