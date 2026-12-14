package com.famari.accounting.repository.receivable;

import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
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
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerInvoiceRepository extends JpaRepository<CustomerInvoice, Long>, JpaSpecificationExecutor<CustomerInvoice> {

    @Override
    @EntityGraph(attributePaths = "customer")
    Page<CustomerInvoice> findAll(Specification<CustomerInvoice> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "chartOfAccount", "lineItems", "lineItems.chartOfAccount"})
    @Query("select i from CustomerInvoice i where i.id = :id")
    Optional<CustomerInvoice> findDetailedById(@Param("id") Long id);

    /** Locks the invoice while a payment is applied. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from CustomerInvoice i where i.id = :id")
    Optional<CustomerInvoice> findByIdForUpdate(@Param("id") Long id);

    Optional<CustomerInvoice> findTopByInvoiceNumberStartingWithOrderByInvoiceNumberDesc(String prefix);

    @EntityGraph(attributePaths = "customer")
    List<CustomerInvoice> findTop5ByOrderByInvoiceDateDescIdDesc();

    @Query("select coalesce(sum(i.amountDue), 0) from CustomerInvoice i where i.status not in :closed")
    BigDecimal sumAmountDueExcluding(@Param("closed") Collection<CustomerInvoiceStatus> closed);

    /**
     * Aging buckets of the open invoices. A due date on/after cutoff30 is "current" (0-30 days overdue),
     * between cutoff60 and cutoff30 is 31-60 days, and so on.
     */
    @Query("select coalesce(sum(i.amountDue), 0) as totalOutstanding, "
            + "coalesce(sum(case when i.dueDate >= :cutoff30 then i.amountDue else cast(0 as BigDecimal) end), 0) as currentAmount, "
            + "coalesce(sum(case when i.dueDate < :cutoff30 and i.dueDate >= :cutoff60 then i.amountDue else cast(0 as BigDecimal) end), 0) as days31To60, "
            + "coalesce(sum(case when i.dueDate < :cutoff60 and i.dueDate >= :cutoff90 then i.amountDue else cast(0 as BigDecimal) end), 0) as days61To90, "
            + "coalesce(sum(case when i.dueDate < :cutoff90 then i.amountDue else cast(0 as BigDecimal) end), 0) as over90, "
            + "count(i) as invoiceCount "
            + "from CustomerInvoice i where i.status not in :closed and i.amountDue > 0")
    ReceivableAgingView agingTotals(@Param("closed") Collection<CustomerInvoiceStatus> closed,
                                    @Param("cutoff30") LocalDate cutoff30,
                                    @Param("cutoff60") LocalDate cutoff60,
                                    @Param("cutoff90") LocalDate cutoff90);
}
