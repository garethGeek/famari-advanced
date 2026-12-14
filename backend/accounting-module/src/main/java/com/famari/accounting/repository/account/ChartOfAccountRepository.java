package com.famari.accounting.repository.account;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChartOfAccountRepository extends JpaRepository<ChartOfAccount, Long>, JpaSpecificationExecutor<ChartOfAccount> {

    @Override
    @EntityGraph(attributePaths = "parentAccount")
    Page<ChartOfAccount> findAll(Specification<ChartOfAccount> spec, Pageable pageable);

    @EntityGraph(attributePaths = "parentAccount")
    @Query("select a from ChartOfAccount a where a.id = :id")
    Optional<ChartOfAccount> findWithParentById(@Param("id") Long id);

    /** Locks the row so a concurrent posting cannot change current_balance while the account is edited. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from ChartOfAccount a where a.id = :id")
    Optional<ChartOfAccount> findByIdForUpdate(@Param("id") Long id);

    Optional<ChartOfAccount> findByAccountCode(String accountCode);

    boolean existsByAccountCodeIgnoreCase(String accountCode);

    boolean existsByAccountCodeIgnoreCaseAndIdNot(String accountCode, Long id);

    boolean existsByParentAccountId(Long parentAccountId);

    /** Atomic balance change (posting a journal entry). */
    @Modifying(flushAutomatically = true)
    @Query("update ChartOfAccount a set a.currentBalance = a.currentBalance + :delta where a.id = :id")
    int addToBalance(@Param("id") Long id, @Param("delta") BigDecimal delta);

    @Query("select a.accountType as accountType, coalesce(sum(a.currentBalance), 0) as total, count(a) as accountCount "
            + "from ChartOfAccount a group by a.accountType")
    List<AccountTypeTotalView> sumBalancesByType();

    @Query("select coalesce(sum(a.currentBalance), 0) from ChartOfAccount a where a.accountSubtype = :subtype")
    BigDecimal sumBalanceBySubtype(@Param("subtype") ChartOfAccountAccountSubtype subtype);
}
