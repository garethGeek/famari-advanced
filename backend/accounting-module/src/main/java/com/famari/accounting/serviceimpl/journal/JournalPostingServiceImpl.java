package com.famari.accounting.serviceimpl.journal;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.entity.journal.JournalEntryDetail;
import com.famari.accounting.enums.journal.JournalEntryStatus;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.journal.JournalEntryRepository;
import com.famari.accounting.service.journal.JournalPostingService;
import com.famari.accounting.service.journal.PostingLine;
import com.famari.accounting.util.AccountBalanceUtil;
import com.famari.common.exception.BadRequestException;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JournalPostingServiceImpl implements JournalPostingService {

    private final JournalEntryRepository journalEntryRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final UserRepository userRepository;
    private final LoggedUser loggedUser;

    @Override
    @Transactional(readOnly = true)
    public String nextJournalNumber() {
        String prefix = AccountingConstants.JOURNAL_PREFIX + LocalDate.now().getYear() + "-";
        String last = journalEntryRepository.findTopByJournalNumberStartingWithOrderByJournalNumberDesc(prefix)
                .map(JournalEntry::getJournalNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, AccountingConstants.NUMBER_PADDING);
    }

    @Override
    @Transactional(readOnly = true)
    public User currentUser() {
        return userRepository.getReferenceById(loggedUser.require().id());
    }

    @Override
    @Transactional
    public void applyToBalances(JournalEntry entry) {
        Map<Long, BigDecimal> deltas = new LinkedHashMap<>();
        for (JournalEntryDetail d : entry.getDetails()) {
            ChartOfAccount account = d.getAccount();
            BigDecimal effect = AccountBalanceUtil.balanceEffect(account.getAccountType(), d.getDebitAmount(), d.getCreditAmount());
            deltas.merge(account.getId(), effect, MoneyUtil::add);
        }
        deltas.forEach((accountId, delta) -> {
            if (delta.signum() != 0) {
                chartOfAccountRepository.addToBalance(accountId, delta);
            }
        });
        log.debug("Applied journal {} to {} account balance(s)", entry.getJournalNumber(), deltas.size());
    }

    @Override
    @Transactional
    public JournalEntry createPosted(LocalDate transactionDate, String description, String referenceType, Long referenceId,
                                     List<PostingLine> lines) {
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (PostingLine line : lines) {
            BigDecimal debit = MoneyUtil.round(line.debit());
            BigDecimal credit = MoneyUtil.round(line.credit());
            if (debit.signum() < 0 || credit.signum() < 0 || (debit.signum() > 0) == (credit.signum() > 0)) {
                throw new BadRequestException("Each journal line needs either a debit or a credit amount");
            }
            totalDebit = MoneyUtil.add(totalDebit, debit);
            totalCredit = MoneyUtil.add(totalCredit, credit);
        }
        if (lines.size() < 2 || totalDebit.signum() == 0 || totalDebit.compareTo(totalCredit) != 0) {
            throw new BadRequestException("Total debits must equal total credits.");
        }

        User user = currentUser();
        JournalEntry entry = new JournalEntry();
        entry.setJournalNumber(nextJournalNumber());
        entry.setTransactionDate(transactionDate);
        entry.setReferenceType(referenceType);
        entry.setReferenceId(referenceId);
        entry.setDescription(description);
        entry.setTotalDebit(totalDebit);
        entry.setTotalCredit(totalCredit);
        entry.setStatus(JournalEntryStatus.POSTED);
        entry.setCreatedByUser(user);
        entry.setApprovedBy(user);
        entry.setApprovedAt(LocalDateTime.now());
        for (PostingLine line : lines) {
            JournalEntryDetail detail = new JournalEntryDetail();
            detail.setJournalEntry(entry);
            detail.setAccount(line.account());
            detail.setDescription(line.description());
            detail.setDebitAmount(MoneyUtil.round(line.debit()));
            detail.setCreditAmount(MoneyUtil.round(line.credit()));
            entry.getDetails().add(detail);
        }
        journalEntryRepository.save(entry);
        applyToBalances(entry);
        return entry;
    }
}
