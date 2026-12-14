package com.famari.accounting.repository.tax;

import com.famari.accounting.entity.tax.TaxConfiguration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaxConfigurationRepository extends JpaRepository<TaxConfiguration, Long>, JpaSpecificationExecutor<TaxConfiguration> {

    @Override
    @EntityGraph(attributePaths = "chartOfAccount")
    Page<TaxConfiguration> findAll(Specification<TaxConfiguration> spec, Pageable pageable);

    @EntityGraph(attributePaths = "chartOfAccount")
    @Query("select t from TaxConfiguration t where t.id = :id")
    Optional<TaxConfiguration> findDetailedById(@Param("id") Long id);

    boolean existsByTaxCodeIgnoreCase(String taxCode);

    boolean existsByTaxCodeIgnoreCaseAndIdNot(String taxCode, Long id);

    /** PHP TaxConfiguration::scopeActive: active, already effective and not ended. */
    @Query("select t from TaxConfiguration t where t.isActive = true and t.effectiveDate <= :today "
            + "and (t.endDate is null or t.endDate >= :today) order by t.taxName")
    List<TaxConfiguration> findEffective(@Param("today") LocalDate today);
}
