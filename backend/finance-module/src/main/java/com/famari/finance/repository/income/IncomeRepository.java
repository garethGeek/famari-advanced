package com.famari.finance.repository.income;

import com.famari.finance.entity.income.Income;
import com.famari.finance.enums.income.IncomePaymentStatus;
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
public interface IncomeRepository extends JpaRepository<Income, Long>, JpaSpecificationExecutor<Income> {

    /** List page: customer, trip and order fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"customer", "trip", "order"})
    Page<Income> findAll(Specification<Income> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "trip", "order"})
    Optional<Income> findWithRelationsById(Long id);

    /** Last income number of a year prefix ("INC-2026-"), for the next sequence. */
    Optional<Income> findTopByIncomeNumberStartingWithOrderByIncomeNumberDesc(String prefix);

    @Query("select sum(i.netAmount) from Income i where i.paymentStatus <> :excluded")
    BigDecimal sumNetAmountExcludingStatus(@Param("excluded") IncomePaymentStatus excluded);

    @Query("select sum(i.netAmount) from Income i where i.paymentStatus = :status")
    BigDecimal sumNetAmountByStatus(@Param("status") IncomePaymentStatus status);

    @Query("select sum(i.amountDue) from Income i where i.paymentStatus = :status")
    BigDecimal sumAmountDueByStatus(@Param("status") IncomePaymentStatus status);

    /** Income::scopeOverdue: status overdue, or pending with a due date before today. */
    @Query("select sum(i.amountDue) from Income i where i.paymentStatus = :overdue "
            + "or (i.paymentStatus = :pending and i.dueDate is not null and i.dueDate < :today)")
    BigDecimal sumOverdueAmountDue(@Param("overdue") IncomePaymentStatus overdue,
                                   @Param("pending") IncomePaymentStatus pending,
                                   @Param("today") LocalDate today);
}
