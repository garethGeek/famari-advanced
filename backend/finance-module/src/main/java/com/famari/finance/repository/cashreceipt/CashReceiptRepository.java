package com.famari.finance.repository.cashreceipt;

import com.famari.finance.entity.cashreceipt.CashReceipt;
import com.famari.finance.enums.cashreceipt.CashReceiptStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CashReceiptRepository extends JpaRepository<CashReceipt, Long>, JpaSpecificationExecutor<CashReceipt> {

    /** List page: bank account fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"bankAccount"})
    Page<CashReceipt> findAll(Specification<CashReceipt> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"bankAccount"})
    Optional<CashReceipt> findWithBankAccountById(Long id);

    /** Last receipt number of a day prefix ("RCP-20261208-"), for the next sequence. */
    Optional<CashReceipt> findTopByReceiptNumberStartingWithOrderByReceiptNumberDesc(String prefix);

    @Query("select sum(c.amount) from CashReceipt c "
            + "where c.receiptDate between :from and :to and c.status <> :excluded")
    BigDecimal sumAmountBetweenExcludingStatus(@Param("from") LocalDate from,
                                               @Param("to") LocalDate to,
                                               @Param("excluded") CashReceiptStatus excluded);

    long countByStatus(CashReceiptStatus status);
}
