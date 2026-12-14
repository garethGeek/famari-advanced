package com.famari.accounting.repository.receivable;

import com.famari.accounting.entity.receivable.CustomerPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerPaymentRepository extends JpaRepository<CustomerPayment, Long>, JpaSpecificationExecutor<CustomerPayment> {

    @Override
    @EntityGraph(attributePaths = {"customer", "customerInvoice", "bankAccount"})
    Page<CustomerPayment> findAll(Specification<CustomerPayment> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "customerInvoice", "bankAccount"})
    @Query("select p from CustomerPayment p where p.id = :id")
    Optional<CustomerPayment> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer", "customerInvoice", "bankAccount"})
    List<CustomerPayment> findByCustomerInvoiceIdOrderByPaymentDateDescIdDesc(Long customerInvoiceId);

    Optional<CustomerPayment> findTopByPaymentNumberStartingWithOrderByPaymentNumberDesc(String prefix);

    @EntityGraph(attributePaths = {"customer", "customerInvoice"})
    List<CustomerPayment> findTop5ByOrderByPaymentDateDescIdDesc();

    @Query("select coalesce(sum(p.amount), 0) from CustomerPayment p where p.paymentDate between :from and :to")
    BigDecimal sumAmountBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    boolean existsByBankAccountId(Long bankAccountId);
}
