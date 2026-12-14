package com.famari.accounting.repository.journal;

import com.famari.accounting.entity.journal.JournalEntryDetail;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.enums.journal.JournalEntryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface JournalEntryDetailRepository extends JpaRepository<JournalEntryDetail, Long>, JpaSpecificationExecutor<JournalEntryDetail> {

    boolean existsByAccountId(Long accountId);

    /** Debits/credits per account of the entries with the given statuses dated on or before asOf. */
    @Query("select d.account.id as accountId, coalesce(sum(d.debitAmount), 0) as debit, coalesce(sum(d.creditAmount), 0) as credit "
            + "from JournalEntryDetail d join d.journalEntry je "
            + "where je.status in :statuses and je.transactionDate <= :asOf group by d.account.id")
    List<AccountMovementView> sumByAccountUpTo(@Param("statuses") Collection<JournalEntryStatus> statuses,
                                               @Param("asOf") LocalDate asOf);

    /** Debits/credits per account of the entries with the given statuses dated between from and to. */
    @Query("select d.account.id as accountId, coalesce(sum(d.debitAmount), 0) as debit, coalesce(sum(d.creditAmount), 0) as credit "
            + "from JournalEntryDetail d join d.journalEntry je "
            + "where je.status in :statuses and je.transactionDate between :from and :to group by d.account.id")
    List<AccountMovementView> sumByAccountBetween(@Param("statuses") Collection<JournalEntryStatus> statuses,
                                                  @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Credits minus debits on all accounts of one type between two dates (revenue of a month, for example). */
    @Query("select coalesce(sum(d.creditAmount), 0) - coalesce(sum(d.debitAmount), 0) "
            + "from JournalEntryDetail d join d.journalEntry je join d.account a "
            + "where je.status in :statuses and a.accountType = :type and je.transactionDate between :from and :to")
    BigDecimal sumCreditMinusDebitByTypeBetween(@Param("statuses") Collection<JournalEntryStatus> statuses,
                                                @Param("type") ChartOfAccountAccountType type,
                                                @Param("from") LocalDate from, @Param("to") LocalDate to);
}
