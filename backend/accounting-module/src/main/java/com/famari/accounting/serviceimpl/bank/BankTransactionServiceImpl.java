package com.famari.accounting.serviceimpl.bank;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.bank.BankTransactionRequestDto;
import com.famari.accounting.dto.bank.BankTransactionResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.bank.BankTransaction;
import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import com.famari.accounting.mapper.bank.BankTransactionMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.bank.BankTransactionRepository;
import com.famari.accounting.repository.bank.RunningBalanceView;
import com.famari.accounting.service.bank.BankTransactionService;
import com.famari.accounting.service.journal.JournalPostingService;
import com.famari.accounting.service.journal.PostingLine;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankTransactionServiceImpl implements BankTransactionService {

    private final BankTransactionRepository transactionRepository;
    private final BankAccountRepository bankAccountRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final JournalPostingService postingService;
    private final BankTransactionMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<BankTransactionResponseDto> search(String search, Long bankAccountId, BankTransactionTransactionType type,
                                                   Boolean isReconciled, LocalDate from, LocalDate to, Pageable pageable) {
        Specification<BankTransaction> spec = Specification
                .where(SpecificationUtil.<BankTransaction>search(search, "description", "referenceNumber", "payeePayer"))
                .and(SpecificationUtil.equal("bankAccount.id", bankAccountId))
                .and(SpecificationUtil.equal("transactionType", type))
                .and(SpecificationUtil.equal("isReconciled", isReconciled))
                .and(SpecificationUtil.dateBetween("transactionDate", from, to));
        Page<BankTransaction> page = transactionRepository.findAll(spec, pageable);
        Map<Long, BigDecimal> balances = runningBalances(page.getContent());
        return page.map(t -> mapper.toDto(t, balances.get(t.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankTransactionResponseDto> recent(Long bankAccountId, int limit) {
        Specification<BankTransaction> spec = Specification.where(SpecificationUtil.equal("bankAccount.id", bankAccountId));
        Pageable pageable = PageRequest.of(0, Math.max(1, limit), Sort.by(Sort.Order.desc("transactionDate"), Sort.Order.desc("id")));
        List<BankTransaction> rows = transactionRepository.findAll(spec, pageable).getContent();
        Map<Long, BigDecimal> balances = runningBalances(rows);
        return rows.stream().map(t -> mapper.toDto(t, balances.get(t.getId()))).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BankTransactionResponseDto getById(Long id) {
        BankTransaction t = transactionRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank transaction", id));
        return mapper.toDto(t, runningBalances(List.of(t)).get(id));
    }

    @Override
    @Transactional
    public BankTransactionResponseDto create(BankTransactionRequestDto request) {
        BankTransactionTransactionType type = request.getTransactionType();
        if (type != BankTransactionTransactionType.DEPOSIT && type != BankTransactionTransactionType.WITHDRAWAL) {
            throw new BadRequestException("Only deposits and withdrawals can be recorded here.");
        }
        BankAccount account = bankAccountRepository.findByIdForUpdate(request.getBankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank account", request.getBankAccountId()));
        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new InvalidStateException("Bank account " + account.getAccountName() + " is inactive.");
        }
        ChartOfAccount contra = null;
        if (request.getContraAccountId() != null) {
            contra = chartOfAccountRepository.findById(request.getContraAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account", request.getContraAccountId()));
            if (!Boolean.TRUE.equals(contra.getIsActive())) {
                throw new BadRequestException("Account " + contra.getAccountCode() + " is inactive.");
            }
            if (contra.getId().equals(account.getChartOfAccount().getId())) {
                throw new BadRequestException("The contra account must differ from the bank's ledger account.");
            }
        }

        BigDecimal amount = MoneyUtil.round(request.getAmount());
        BankTransaction t = new BankTransaction();
        t.setBankAccount(account);
        t.setTransactionType(type);
        t.setAmount(amount);
        t.setTransactionDate(request.getTransactionDate());
        t.setDescription(request.getDescription().trim());
        t.setReferenceNumber(StringUtil.trimToNull(request.getReferenceNumber()));
        t.setPayeePayer(StringUtil.trimToNull(request.getPayeePayer()));
        t.setIsReconciled(false);
        transactionRepository.save(t);

        boolean deposit = type == BankTransactionTransactionType.DEPOSIT;
        bankAccountRepository.addToBalance(account.getId(), deposit ? amount : amount.negate());

        if (contra != null) {
            ChartOfAccount bankLedger = account.getChartOfAccount();
            List<PostingLine> lines = deposit
                    ? List.of(PostingLine.debit(bankLedger, amount, t.getDescription()), PostingLine.credit(contra, amount, t.getDescription()))
                    : List.of(PostingLine.debit(contra, amount, t.getDescription()), PostingLine.credit(bankLedger, amount, t.getDescription()));
            JournalEntry entry = postingService.createPosted(t.getTransactionDate(),
                    (deposit ? "Bank deposit: " : "Bank withdrawal: ") + t.getDescription(),
                    AccountingConstants.REF_BANK_TRANSACTION, t.getId(), lines);
            t.setJournalEntry(entry);
        }

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("bank_account_id", account.getId());
        details.put("type", type.name());
        details.put("amount", amount);
        if (t.getJournalEntry() != null) {
            details.put("journal_number", t.getJournalEntry().getJournalNumber());
        }
        auditTrail.log("bank_transaction.created", "BankTransaction", t.getId(), details);
        transactionRepository.flush();
        return mapper.toDto(t, runningBalances(List.of(t)).get(t.getId()));
    }

    /** Opening balance of the account + running total up to each transaction (one native query). */
    private Map<Long, BigDecimal> runningBalances(List<BankTransaction> rows) {
        Map<Long, BigDecimal> result = new HashMap<>();
        if (rows.isEmpty()) {
            return result;
        }
        Set<Long> accountIds = new HashSet<>();
        Map<Long, BigDecimal> openingByTx = new HashMap<>();
        for (BankTransaction t : rows) {
            accountIds.add(t.getBankAccount().getId());
            openingByTx.put(t.getId(), t.getBankAccount().getOpeningBalance());
        }
        for (RunningBalanceView v : transactionRepository.runningTotals(accountIds, openingByTx.keySet())) {
            result.put(v.getId(), MoneyUtil.add(openingByTx.get(v.getId()), v.getRunning()));
        }
        return result;
    }
}
