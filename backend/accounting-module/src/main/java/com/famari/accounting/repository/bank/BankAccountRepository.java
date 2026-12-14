package com.famari.accounting.repository.bank;

import com.famari.accounting.entity.bank.BankAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long>, JpaSpecificationExecutor<BankAccount> {

    @Override
    @EntityGraph(attributePaths = "chartOfAccount")
    Page<BankAccount> findAll(Specification<BankAccount> spec, Pageable pageable);

    @EntityGraph(attributePaths = "chartOfAccount")
    @Query("select b from BankAccount b where b.id = :id")
    Optional<BankAccount> findWithAccountById(@Param("id") Long id);

    @EntityGraph(attributePaths = "chartOfAccount")
    List<BankAccount> findByIsActiveTrueOrderByAccountNameAsc();

    /** Locks the account while its balance changes (bank transaction, default flag). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BankAccount b where b.id = :id")
    Optional<BankAccount> findByIdForUpdate(@Param("id") Long id);

    long countByIsActiveTrue();

    boolean existsByChartOfAccountId(Long chartOfAccountId);

    boolean existsByAccountNumberIgnoreCaseAndBankNameIgnoreCase(String accountNumber, String bankName);

    boolean existsByAccountNumberIgnoreCaseAndBankNameIgnoreCaseAndIdNot(String accountNumber, String bankName, Long id);

    @Query("select coalesce(sum(b.currentBalance), 0) from BankAccount b")
    BigDecimal sumCurrentBalance();

    /** Chart-of-account ids used by bank accounts (the cash accounts of the cash-flow report). */
    @Query("select distinct b.chartOfAccount.id from BankAccount b")
    List<Long> findLinkedChartOfAccountIds();

    /** Atomic balance change (bank transaction). */
    @Modifying(flushAutomatically = true)
    @Query("update BankAccount b set b.currentBalance = b.currentBalance + :delta where b.id = :id")
    int addToBalance(@Param("id") Long id, @Param("delta") BigDecimal delta);

    /** PHP BankAccount::setAsDefault: one default account per currency. */
    @Modifying(flushAutomatically = true)
    @Query("update BankAccount b set b.isDefault = false where b.currency = :currency and b.id <> :id")
    int clearDefaultForCurrency(@Param("currency") String currency, @Param("id") Long id);
}
