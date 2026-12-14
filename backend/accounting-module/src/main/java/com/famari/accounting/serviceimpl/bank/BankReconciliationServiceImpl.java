package com.famari.accounting.serviceimpl.bank;

import com.famari.accounting.dto.bank.BankReconciliationRequestDto;
import com.famari.accounting.dto.bank.BankReconciliationResponseDto;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.bank.BankReconciliation;
import com.famari.accounting.enums.bank.BankReconciliationStatus;
import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import com.famari.accounting.mapper.bank.BankReconciliationMapper;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.bank.BankReconciliationRepository;
import com.famari.accounting.repository.bank.BankTransactionRepository;
import com.famari.accounting.service.bank.BankReconciliationService;
import com.famari.accounting.service.journal.JournalPostingService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class BankReconciliationServiceImpl implements BankReconciliationService {

    private static final List<BankTransactionTransactionType> IN_TYPES =
            List.of(BankTransactionTransactionType.DEPOSIT, BankTransactionTransactionType.TRANSFER_IN);
    private static final List<BankTransactionTransactionType> OUT_TYPES =
            List.of(BankTransactionTransactionType.WITHDRAWAL, BankTransactionTransactionType.TRANSFER_OUT);

    private final BankReconciliationRepository reconciliationRepository;
    private final BankAccountRepository bankAccountRepository;
    private final BankTransactionRepository transactionRepository;
    private final JournalPostingService postingService;
    private final BankReconciliationMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<BankReconciliationResponseDto> search(Long bankAccountId, BankReconciliationStatus status, Pageable pageable) {
        Specification<BankReconciliation> spec = Specification
                .where(SpecificationUtil.<BankReconciliation>equal("bankAccount.id", bankAccountId))
                .and(SpecificationUtil.equal("status", status));
        return reconciliationRepository.findAll(spec, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public BankReconciliationResponseDto getById(Long id) {
        return mapper.toDto(find(id));
    }

    @Override
    @Transactional
    public BankReconciliationResponseDto create(BankReconciliationRequestDto request) {
        BankAccount account = bankAccountRepository.findById(request.getBankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank account", request.getBankAccountId()));
        BankReconciliation r = new BankReconciliation();
        r.setBankAccount(account);
        r.setReconciliationDate(request.getReconciliationDate());
        r.setStatementEndingBalance(MoneyUtil.round(request.getStatementEndingBalance()));
        r.setNotes(StringUtil.trimToNull(request.getNotes()));
        r.setStatus(BankReconciliationStatus.DRAFT);
        recompute(r);
        reconciliationRepository.save(r);
        auditTrail.log("bank_reconciliation.created", "BankReconciliation", r.getId(),
                Map.of("bank_account_id", account.getId(), "difference", r.getDifference()));
        return mapper.toDto(r);
    }

    @Override
    @Transactional
    public BankReconciliationResponseDto complete(Long id) {
        BankReconciliation r = reconciliationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank reconciliation", id));
        if (r.getStatus() != BankReconciliationStatus.DRAFT) {
            throw new InvalidStateException("Only draft reconciliations can be completed.");
        }
        recompute(r);
        if (r.getDifference().signum() != 0) {
            throw new InvalidStateException("The statement and book balances differ by " + r.getDifference()
                    + "; record the missing transactions first.");
        }
        int marked = transactionRepository.markReconciledUpTo(r.getBankAccount().getId(), r.getReconciliationDate());
        r.setStatus(BankReconciliationStatus.COMPLETED);
        r.setReconciledBy(postingService.currentUser());
        reconciliationRepository.save(r);
        auditTrail.log("bank_reconciliation.completed", "BankReconciliation", id, Map.of("transactions", marked));
        return mapper.toDto(find(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        BankReconciliation r = reconciliationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank reconciliation", id));
        if (r.getStatus() != BankReconciliationStatus.DRAFT) {
            throw new InvalidStateException("Only draft reconciliations can be deleted.");
        }
        reconciliationRepository.delete(r);
        auditTrail.log("bank_reconciliation.deleted", "BankReconciliation", id, Map.of("status", r.getStatus().name()));
    }

    private BankReconciliation find(Long id) {
        return reconciliationRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank reconciliation", id));
    }

    /** Book balance = opening + money in - money out up to the reconciliation date; difference = statement - book. */
    private void recompute(BankReconciliation r) {
        BankAccount account = r.getBankAccount();
        LocalDate asOf = r.getReconciliationDate();
        BigDecimal in = transactionRepository.sumByAccountAndTypesUpTo(account.getId(), IN_TYPES, asOf);
        BigDecimal out = transactionRepository.sumByAccountAndTypesUpTo(account.getId(), OUT_TYPES, asOf);
        BigDecimal book = MoneyUtil.subtract(MoneyUtil.add(account.getOpeningBalance(), in), out);
        r.setBookEndingBalance(book);
        r.setDifference(MoneyUtil.subtract(r.getStatementEndingBalance(), book));
    }
}
