package com.famari.accounting.repository.currency;

import com.famari.accounting.entity.currency.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long>, JpaSpecificationExecutor<Currency> {

    Optional<Currency> findByCurrencyCodeIgnoreCase(String currencyCode);

    boolean existsByCurrencyCodeIgnoreCase(String currencyCode);

    boolean existsByCurrencyCodeIgnoreCaseAndIdNot(String currencyCode, Long id);

    Optional<Currency> findFirstByIsBaseCurrencyTrue();

    List<Currency> findAllByOrderByCurrencyCodeAsc();

    List<Currency> findByIsActiveTrueOrderByCurrencyCodeAsc();

    /** Only one base currency (PHP Currency::scopeBase). */
    @Modifying(flushAutomatically = true)
    @Query("update Currency c set c.isBaseCurrency = false where c.id <> :id")
    int clearBaseExcept(@Param("id") Long id);
}
