package com.famari.accounting.repository.bank;

import com.famari.accounting.entity.bank.BankReconciliation;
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

import java.util.Optional;

@Repository
public interface BankReconciliationRepository extends JpaRepository<BankReconciliation, Long>, JpaSpecificationExecutor<BankReconciliation> {

    @Override
    @EntityGraph(attributePaths = {"bankAccount", "reconciledBy"})
    Page<BankReconciliation> findAll(Specification<BankReconciliation> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"bankAccount", "reconciledBy"})
    @Query("select r from BankReconciliation r where r.id = :id")
    Optional<BankReconciliation> findDetailedById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from BankReconciliation r where r.id = :id")
    Optional<BankReconciliation> findByIdForUpdate(@Param("id") Long id);

    boolean existsByBankAccountId(Long bankAccountId);
}
