package com.famari.accounting.repository.bank;

import com.famari.accounting.entity.bank.BankTransaction;
import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long>, JpaSpecificationExecutor<BankTransaction> {

    @Override
    @EntityGraph(attributePaths = {"bankAccount", "journalEntry"})
    Page<BankTransaction> findAll(Specification<BankTransaction> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"bankAccount", "journalEntry"})
    @Query("select t from BankTransaction t where t.id = :id")
    Optional<BankTransaction> findDetailedById(@Param("id") Long id);

    boolean existsByBankAccountId(Long bankAccountId);

    /** Sum of the transactions of the given types between two dates (all accounts). */
    @Query("select coalesce(sum(t.amount), 0) from BankTransaction t "
            + "where t.transactionType in :types and t.transactionDate between :from and :to")
    BigDecimal sumByTypesBetween(@Param("types") Collection<BankTransactionTransactionType> types,
                                 @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Sum of one account's transactions of the given types dated on or before asOf. */
    @Query("select coalesce(sum(t.amount), 0) from BankTransaction t "
            + "where t.bankAccount.id = :accountId and t.transactionType in :types and t.transactionDate <= :asOf")
    BigDecimal sumByAccountAndTypesUpTo(@Param("accountId") Long accountId,
                                        @Param("types") Collection<BankTransactionTransactionType> types,
                                        @Param("asOf") LocalDate asOf);

    /** Marks an account's transactions up to a date as reconciled (bank reconciliation completed). */
    @Modifying(flushAutomatically = true)
    @Query("update BankTransaction t set t.isReconciled = true "
            + "where t.bankAccount.id = :accountId and t.isReconciled = false and t.transactionDate <= :asOf")
    int markReconciledUpTo(@Param("accountId") Long accountId, @Param("asOf") LocalDate asOf);

    /**
     * Running total (deposits and transfers in minus withdrawals and transfers out) of each account,
     * in date order, for the requested transaction ids. Add the account's opening balance to get the balance.
     */
    @Query(value = "select x.id as id, x.running as running from ("
            + " select t.id as id, sum(case when t.transaction_type in ('DEPOSIT', 'TRANSFER_IN') then t.amount else -t.amount end)"
            + " over (partition by t.bank_account_id order by t.transaction_date, t.id) as running"
            + " from bank_transactions t where t.bank_account_id in (:accountIds)) x"
            + " where x.id in (:ids)", nativeQuery = true)
    List<RunningBalanceView> runningTotals(@Param("accountIds") Collection<Long> accountIds, @Param("ids") Collection<Long> ids);
}
