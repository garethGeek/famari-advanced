package com.famari.accounting.repository.payable;

import com.famari.accounting.entity.payable.SupplierPayment;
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
public interface SupplierPaymentRepository extends JpaRepository<SupplierPayment, Long>, JpaSpecificationExecutor<SupplierPayment> {

    @Override
    @EntityGraph(attributePaths = {"supplier", "supplierBill", "bankAccount"})
    Page<SupplierPayment> findAll(Specification<SupplierPayment> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"supplier", "supplierBill", "bankAccount"})
    @Query("select p from SupplierPayment p where p.id = :id")
    Optional<SupplierPayment> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"supplier", "supplierBill", "bankAccount"})
    List<SupplierPayment> findBySupplierBillIdOrderByPaymentDateDescIdDesc(Long supplierBillId);

    Optional<SupplierPayment> findTopByPaymentNumberStartingWithOrderByPaymentNumberDesc(String prefix);

    @Query("select coalesce(sum(p.amount), 0) from SupplierPayment p where p.paymentDate between :from and :to")
    BigDecimal sumAmountBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    boolean existsByBankAccountId(Long bankAccountId);
}
