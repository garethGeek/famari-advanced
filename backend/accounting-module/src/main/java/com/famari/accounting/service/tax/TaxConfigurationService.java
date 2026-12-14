package com.famari.accounting.service.tax;

import com.famari.accounting.dto.tax.TaxCalculationDto;
import com.famari.accounting.dto.tax.TaxConfigurationRequestDto;
import com.famari.accounting.dto.tax.TaxConfigurationResponseDto;
import com.famari.accounting.dto.tax.TaxTransactionResponseDto;
import com.famari.accounting.enums.tax.TaxConfigurationTaxType;
import com.famari.accounting.enums.tax.TaxTransactionTransactionType;
import com.famari.common.dto.LookupDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Tax configurations and tax transactions (PHP AccountingController@taxConfigurations, @taxTransactions; TaxConfiguration model). */
public interface TaxConfigurationService {

    Page<TaxConfigurationResponseDto> search(String search, TaxConfigurationTaxType taxType, Boolean isActive, Pageable pageable);

    /** Taxes in effect today (PHP TaxConfiguration::scopeActive); code = tax code. */
    List<LookupDto> lookup();

    TaxConfigurationResponseDto getById(Long id);

    TaxConfigurationResponseDto create(TaxConfigurationRequestDto request);

    TaxConfigurationResponseDto update(Long id, TaxConfigurationRequestDto request);

    void delete(Long id);

    /** PHP TaxConfiguration::calculateTax: amount * rate / 100. */
    TaxCalculationDto calculate(Long id, BigDecimal amount);

    Page<TaxTransactionResponseDto> transactions(Long taxConfigurationId, TaxTransactionTransactionType type,
                                                 LocalDate from, LocalDate to, Pageable pageable);
}
