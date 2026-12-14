package com.famari.accounting.serviceimpl.journal;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.journal.JournalEntryRequestDto;
import com.famari.accounting.dto.journal.JournalEntryResponseDto;
import com.famari.accounting.dto.journal.JournalEntryStatsDto;
import com.famari.accounting.dto.journal.JournalLineRequestDto;
import com.famari.accounting.dto.journal.JournalReverseRequestDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.entity.journal.JournalEntryDetail;
import com.famari.accounting.enums.journal.JournalEntryStatus;
import com.famari.accounting.mapper.journal.JournalEntryMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.journal.JournalEntryRepository;
import com.famari.accounting.service.journal.JournalEntryService;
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
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class JournalEntryServiceImpl implements JournalEntryService {

    /** Reference types the PHP create form offers. */
    private static final Set<String> MANUAL_REFERENCE_TYPES = Set.of("manual", "invoice", "payment", "expense", "adjustment");
    /** Entries created by other features; reversing them here would leave those records out of step. */
    private static final Set<String> SYSTEM_REFERENCE_TYPES = Set.of(
            AccountingConstants.REF_REVERSAL, AccountingConstants.REF_DEPRECIATION, AccountingConstants.REF_BANK_TRANSACTION);

    private final JournalEntryRepository journalEntryRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final JournalPostingService postingService;
    private final JournalEntryMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<JournalEntryResponseDto> search(String search, JournalEntryStatus status, String referenceType,
                                                LocalDate from, LocalDate to, Pageable pageable) {
        Specification<JournalEntry> spec = Specification
                .where(SpecificationUtil.<JournalEntry>search(search, "journalNumber", "description", "referenceType"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("referenceType", StringUtil.trimToNull(referenceType)))
                .and(SpecificationUtil.dateBetween("transactionDate", from, to));
        return journalEntryRepository.findAll(spec, pageable).map(mapper::toListDto);
    }

    @Override
    @Transactional(readOnly = true)
    public JournalEntryStatsDto stats() {
        return JournalEntryStatsDto.builder()
                .totalEntries(journalEntryRepository.count())
                .postedEntries(journalEntryRepository.countByStatus(JournalEntryStatus.POSTED))
                .draftEntries(journalEntryRepository.countByStatus(JournalEntryStatus.DRAFT))
                .reversedEntries(journalEntryRepository.countByStatus(JournalEntryStatus.REVERSED))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public JournalEntryResponseDto getById(Long id) {
        return mapper.toDto(findWithDetails(id));
    }

    @Override
    @Transactional
    public JournalEntryResponseDto create(JournalEntryRequestDto request) {
        // Lines without any amount are skipped, as in PHP
        List<JournalLineRequestDto> lines = request.getDetails().stream()
                .filter(l -> MoneyUtil.zeroIfNull(l.getDebitAmount()).signum() > 0 || MoneyUtil.zeroIfNull(l.getCreditAmount()).signum() > 0)
                .toList();
        for (int i = 0; i < lines.size(); i++) {
            JournalLineRequestDto l = lines.get(i);
            if (MoneyUtil.zeroIfNull(l.getDebitAmount()).signum() > 0 && MoneyUtil.zeroIfNull(l.getCreditAmount()).signum() > 0) {
                throw new BadRequestException("Line " + (i + 1) + ": enter either a debit or a credit amount, not both.");
            }
        }
        if (lines.size() < 2) {
            throw new BadRequestException("A journal entry needs at least two lines with an amount.");
        }
        BigDecimal totalDebit = lines.stream().map(l -> MoneyUtil.round(l.getDebitAmount())).reduce(BigDecimal.ZERO, MoneyUtil::add);
        BigDecimal totalCredit = lines.stream().map(l -> MoneyUtil.round(l.getCreditAmount())).reduce(BigDecimal.ZERO, MoneyUtil::add);
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BadRequestException("Total debits must equal total credits.");
        }

        Map<Long, ChartOfAccount> accounts = loadActiveAccounts(lines.stream().map(JournalLineRequestDto::getAccountId).toList());

        JournalEntry entry = new JournalEntry();
        entry.setJournalNumber(postingService.nextJournalNumber());
        entry.setTransactionDate(request.getTransactionDate());
        entry.setReferenceType(referenceType(request.getReferenceType()));
        entry.setDescription(request.getDescription().trim());
        entry.setTotalDebit(totalDebit);
        entry.setTotalCredit(totalCredit);
        entry.setStatus(JournalEntryStatus.DRAFT);
        entry.setCreatedByUser(postingService.currentUser());
        for (JournalLineRequestDto l : lines) {
            JournalEntryDetail detail = new JournalEntryDetail();
            detail.setJournalEntry(entry);
            detail.setAccount(accounts.get(l.getAccountId()));
            detail.setDescription(StringUtil.trimToNull(l.getDescription()));
            detail.setDebitAmount(MoneyUtil.round(l.getDebitAmount()));
            detail.setCreditAmount(MoneyUtil.round(l.getCreditAmount()));
            entry.getDetails().add(detail);
        }
        journalEntryRepository.save(entry);
        auditTrail.log("journal_entry.created", "JournalEntry", entry.getId(),
                Map.of("journal_number", entry.getJournalNumber(), "total", totalDebit));
        return mapper.toDto(entry);
    }

    @Override
    @Transactional
    public JournalEntryResponseDto post(Long id) {
        lock(id);
        JournalEntry entry = findWithDetails(id);
        if (entry.getStatus() != JournalEntryStatus.DRAFT) {
            throw new InvalidStateException("Only draft journal entries can be posted. This entry is " + entry.getStatus().name().toLowerCase(Locale.ROOT) + ".");
        }
        BigDecimal debits = entry.getDetails().stream().map(JournalEntryDetail::getDebitAmount).reduce(BigDecimal.ZERO, MoneyUtil::add);
        BigDecimal credits = entry.getDetails().stream().map(JournalEntryDetail::getCreditAmount).reduce(BigDecimal.ZERO, MoneyUtil::add);
        if (entry.getDetails().size() < 2 || debits.signum() == 0 || debits.compareTo(credits) != 0) {
            throw new InvalidStateException("Unable to post journal entry. Please check that it is balanced.");
        }
        for (JournalEntryDetail d : entry.getDetails()) {
            if (!Boolean.TRUE.equals(d.getAccount().getIsActive())) {
                throw new InvalidStateException("Account " + d.getAccount().getAccountCode() + " is inactive; activate it before posting.");
            }
        }
        entry.setTotalDebit(debits);
        entry.setTotalCredit(credits);
        entry.setStatus(JournalEntryStatus.POSTED);
        entry.setApprovedBy(postingService.currentUser());
        entry.setApprovedAt(LocalDateTime.now());
        journalEntryRepository.save(entry);
        postingService.applyToBalances(entry);
        auditTrail.log("journal_entry.posted", "JournalEntry", entry.getId(),
                Map.of("journal_number", entry.getJournalNumber(), "total", debits));
        return mapper.toDto(entry);
    }

    @Override
    @Transactional
    public JournalEntryResponseDto reverse(Long id, JournalReverseRequestDto request) {
        lock(id);
        JournalEntry entry = findWithDetails(id);
        if (entry.getStatus() != JournalEntryStatus.POSTED) {
            throw new InvalidStateException("Only posted journal entries can be reversed.");
        }
        if (entry.getReferenceType() != null && SYSTEM_REFERENCE_TYPES.contains(entry.getReferenceType())) {
            throw new InvalidStateException("This entry was generated automatically (" + entry.getReferenceType().replace('_', ' ')
                    + ") and cannot be reversed here.");
        }
        LocalDate reversalDate = request.getReversalDate() == null ? LocalDate.now() : request.getReversalDate();
        if (reversalDate.isBefore(entry.getTransactionDate())) {
            throw new BadRequestException("The reversal date cannot be before the entry date.");
        }
        String reason = request.getReason().trim();
        List<PostingLine> lines = new ArrayList<>();
        for (JournalEntryDetail d : entry.getDetails()) {
            String text = "Reversal" + (d.getDescription() == null ? "" : ": " + d.getDescription());
            lines.add(new PostingLine(d.getAccount(), d.getCreditAmount(), d.getDebitAmount(), text));
        }
        JournalEntry reversal = postingService.createPosted(reversalDate,
                "Reversal of " + entry.getJournalNumber() + ": " + reason,
                AccountingConstants.REF_REVERSAL, entry.getId(), lines);

        entry.setStatus(JournalEntryStatus.REVERSED);
        entry.setReversedBy(postingService.currentUser());
        entry.setReversedAt(LocalDateTime.now());
        entry.setReversalReason(reason);
        journalEntryRepository.save(entry);
        auditTrail.log("journal_entry.reversed", "JournalEntry", entry.getId(),
                Map.of("journal_number", entry.getJournalNumber(), "reversal_number", reversal.getJournalNumber(), "reason", reason));
        return mapper.toDto(entry);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        JournalEntry entry = lock(id);
        if (entry.getStatus() != JournalEntryStatus.DRAFT) {
            throw new InvalidStateException("Only draft journal entries can be deleted. Reverse a posted entry instead.");
        }
        auditTrail.log("journal_entry.deleted", "JournalEntry", entry.getId(), Map.of("journal_number", entry.getJournalNumber()));
        journalEntryRepository.delete(entry);
    }

    private JournalEntry lock(Long id) {
        return journalEntryRepository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Journal entry", id));
    }

    private JournalEntry findWithDetails(Long id) {
        return journalEntryRepository.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("Journal entry", id));
    }

    private Map<Long, ChartOfAccount> loadActiveAccounts(List<Long> ids) {
        Map<Long, ChartOfAccount> accounts = chartOfAccountRepository.findAllById(Set.copyOf(ids)).stream()
                .collect(Collectors.toMap(ChartOfAccount::getId, Function.identity()));
        for (Long accountId : ids) {
            ChartOfAccount account = accounts.get(accountId);
            if (account == null) {
                throw new ResourceNotFoundException("Account", accountId);
            }
            if (!Boolean.TRUE.equals(account.getIsActive())) {
                throw new BadRequestException("Account " + account.getAccountCode() + " - " + account.getAccountName() + " is inactive.");
            }
        }
        return accounts;
    }

    private static String referenceType(String value) {
        String type = StringUtil.trimToNull(value);
        if (type == null) {
            return AccountingConstants.REF_MANUAL;
        }
        type = type.toLowerCase(Locale.ROOT);
        if (!MANUAL_REFERENCE_TYPES.contains(type)) {
            throw new BadRequestException("Reference type must be one of " + String.join(", ", MANUAL_REFERENCE_TYPES.stream().sorted().toList()) + ".");
        }
        return type;
    }
}
