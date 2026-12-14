package com.famari.accounting.repository.payable;

import com.famari.accounting.entity.payable.SupplierBill;
import com.famari.accounting.enums.payable.SupplierBillStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

@Repository
public interface SupplierBillRepository extends JpaRepository<SupplierBill, Long>, JpaSpecificationExecutor<SupplierBill> {

    @Override
    @EntityGraph(attributePaths = "supplier")
    Page<SupplierBill> findAll(Specification<SupplierBill> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"supplier", "createdByUser", "approvedBy", "billLineItems", "billLineItems.chartOfAccount"})
    @Query("select b from SupplierBill b where b.id = :id")
    Optional<SupplierBill> findDetailedById(@Param("id") Long id);

    /** Locks the bill while a payment is applied. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from SupplierBill b where b.id = :id")
    Optional<SupplierBill> findByIdForUpdate(@Param("id") Long id);

    Optional<SupplierBill> findTopByBillNumberStartingWithOrderByBillNumberDesc(String prefix);

    @Query("select coalesce(sum(b.outstandingAmount), 0) from SupplierBill b where b.status not in :closed")
    BigDecimal sumOutstandingExcluding(@Param("closed") Collection<SupplierBillStatus> closed);

    @Query("select coalesce(sum(b.outstandingAmount), 0) as totalOutstanding, count(b) as billCount, "
            + "coalesce(sum(case when b.dueDate < :today then b.outstandingAmount else cast(0 as BigDecimal) end), 0) as overdueAmount, "
            + "coalesce(sum(case when b.dueDate < :today then 1 else 0 end), 0) as overdueCount, "
            + "coalesce(sum(case when b.dueDate between :today and :weekEnd then b.outstandingAmount else cast(0 as BigDecimal) end), 0) as dueThisWeekAmount, "
            + "coalesce(sum(case when b.dueDate between :today and :weekEnd then 1 else 0 end), 0) as dueThisWeekCount "
            + "from SupplierBill b where b.status not in :closed")
    PayableTotalsView openTotals(@Param("closed") Collection<SupplierBillStatus> closed,
                                 @Param("today") LocalDate today,
                                 @Param("weekEnd") LocalDate weekEnd);
}
