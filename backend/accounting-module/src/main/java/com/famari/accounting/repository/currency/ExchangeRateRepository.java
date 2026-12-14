package com.famari.accounting.repository.currency;

import com.famari.accounting.entity.currency.ExchangeRate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long>, JpaSpecificationExecutor<ExchangeRate> {

    @Override
    @EntityGraph(attributePaths = "currency")
    Page<ExchangeRate> findAll(Specification<ExchangeRate> spec, Pageable pageable);

    Optional<ExchangeRate> findByCurrencyIdAndRateDate(Long currencyId, LocalDate rateDate);

    boolean existsByCurrencyId(Long currencyId);

    /** Latest rate of every currency that has one. */
    @Query("select r from ExchangeRate r join fetch r.currency c "
            + "where r.rateDate = (select max(r2.rateDate) from ExchangeRate r2 where r2.currency = r.currency) "
            + "order by c.currencyCode")
    List<ExchangeRate> findLatestPerCurrency();
}
