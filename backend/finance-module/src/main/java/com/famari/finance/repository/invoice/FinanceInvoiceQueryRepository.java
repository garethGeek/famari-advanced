package com.famari.finance.repository.invoice;

import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.CustomerPayment;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Queries on the accounting-owned customer_invoices / customer_payments tables that the accounting
 * repositories do not offer (kept in the finance module so the accounting files stay untouched).
 */
@Repository
public class FinanceInvoiceQueryRepository {

    @PersistenceContext
    private EntityManager em;

    /** Invoice with customer, trip and order (line items and payments are loaded separately). */
    public Optional<CustomerInvoice> findWithRelationsById(Long id) {
        return em.createQuery("select i from CustomerInvoice i "
                        + "left join fetch i.customer left join fetch i.trip left join fetch i.order "
                        + "where i.id = :id", CustomerInvoice.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    /** Payments of one invoice, oldest first. */
    public List<CustomerPayment> findPayments(Long invoiceId) {
        return em.createQuery("select p from CustomerPayment p where p.customerInvoice.id = :id "
                        + "order by p.paymentDate asc, p.id asc", CustomerPayment.class)
                .setParameter("id", invoiceId)
                .getResultList();
    }

    public boolean hasPayments(Long invoiceId) {
        Long count = em.createQuery("select count(p) from CustomerPayment p where p.customerInvoice.id = :id", Long.class)
                .setParameter("id", invoiceId)
                .getSingleResult();
        return count != null && count > 0;
    }

    /** Highest invoice number starting with the prefix (e.g. "INV-202612"), or null. */
    public String findLastInvoiceNumber(String prefix) {
        return em.createQuery("select i.invoiceNumber from CustomerInvoice i where i.invoiceNumber like :prefix "
                        + "order by i.invoiceNumber desc", String.class)
                .setParameter("prefix", prefix + "%")
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    /** Highest customer payment number starting with the prefix (e.g. "PAY-202612-"), or null. */
    public String findLastPaymentNumber(String prefix) {
        return em.createQuery("select p.paymentNumber from CustomerPayment p where p.paymentNumber like :prefix "
                        + "order by p.paymentNumber desc", String.class)
                .setParameter("prefix", prefix + "%")
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public BigDecimal sumTotalAmountExcluding(CustomerInvoiceStatus excluded) {
        return em.createQuery("select sum(i.totalAmount) from CustomerInvoice i where i.status <> :excluded", BigDecimal.class)
                .setParameter("excluded", excluded)
                .getSingleResult();
    }

    public BigDecimal sumTotalAmountByStatus(CustomerInvoiceStatus status) {
        return em.createQuery("select sum(i.totalAmount) from CustomerInvoice i where i.status = :status", BigDecimal.class)
                .setParameter("status", status)
                .getSingleResult();
    }

    public BigDecimal sumAmountDueByStatus(CustomerInvoiceStatus status) {
        return em.createQuery("select sum(i.amountDue) from CustomerInvoice i where i.status = :status", BigDecimal.class)
                .setParameter("status", status)
                .getSingleResult();
    }

    /** Status overdue, or one of the open statuses with a due date before today (CustomerInvoice::scopeOverdue). */
    public BigDecimal sumOverdueAmountDue(LocalDate today, Collection<CustomerInvoiceStatus> openStatuses) {
        return em.createQuery("select sum(i.amountDue) from CustomerInvoice i where i.status = :overdue "
                        + "or (i.dueDate < :today and i.status in :open)", BigDecimal.class)
                .setParameter("overdue", CustomerInvoiceStatus.OVERDUE)
                .setParameter("today", today)
                .setParameter("open", openStatuses)
                .getSingleResult();
    }
}
