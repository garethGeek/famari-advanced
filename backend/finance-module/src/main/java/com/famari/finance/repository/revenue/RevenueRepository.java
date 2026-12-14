package com.famari.finance.repository.revenue;

import com.famari.finance.entity.revenue.Revenue;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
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
public interface RevenueRepository extends JpaRepository<Revenue, Long>, JpaSpecificationExecutor<Revenue> {

    /** List page: customer, trip and order fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"customer", "trip", "order"})
    Page<Revenue> findAll(Specification<Revenue> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "trip", "order"})
    Optional<Revenue> findWithRelationsById(Long id);

    /** Last revenue number of a month prefix ("REV-202612"), for the next sequence. */
    Optional<Revenue> findTopByRevenueNumberStartingWithOrderByRevenueNumberDesc(String prefix);

    @Query("select sum(r.totalAmount) from Revenue r")
    BigDecimal sumTotalAmount();

    @Query("select sum(r.totalAmount) from Revenue r where r.paymentStatus = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") RevenuePaymentStatus status);

    @Query("select sum(r.amountDue) from Revenue r where r.paymentStatus = :status")
    BigDecimal sumAmountDueByStatus(@Param("status") RevenuePaymentStatus status);

    /** Revenue::scopeOverdue: status overdue, or pending with a revenue date before the cutoff (today - 30 days). */
    @Query("select sum(r.amountDue) from Revenue r where r.paymentStatus = :overdue "
            + "or (r.paymentStatus = :pending and r.revenueDate < :cutoff)")
    BigDecimal sumOverdueAmountDue(@Param("overdue") RevenuePaymentStatus overdue,
                                   @Param("pending") RevenuePaymentStatus pending,
                                   @Param("cutoff") LocalDate cutoff);
}
