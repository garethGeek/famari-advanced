package com.famari.accounting.repository.tax;

import com.famari.accounting.entity.tax.TaxTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface TaxTransactionRepository extends JpaRepository<TaxTransaction, Long>, JpaSpecificationExecutor<TaxTransaction> {

    @Override
    @EntityGraph(attributePaths = {"taxConfiguration", "journalEntry"})
    Page<TaxTransaction> findAll(Specification<TaxTransaction> spec, Pageable pageable);

    boolean existsByTaxConfigurationId(Long taxConfigurationId);
}
