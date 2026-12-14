package com.famari.accounting.service.currency;

import com.famari.accounting.dto.currency.ExchangeRateRequestDto;
import com.famari.accounting.dto.currency.ExchangeRateResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/** Exchange rates against the base currency (PHP AccountingController@exchangeRates, @updateExchangeRates). */
public interface ExchangeRateService {

    Page<ExchangeRateResponseDto> search(Long currencyId, LocalDate from, LocalDate to, Pageable pageable);

    /** Latest rate of every currency. */
    List<ExchangeRateResponseDto> latest();

    /** Saves the rates of one date (one row per currency and date; an existing row is updated). */
    List<ExchangeRateResponseDto> save(ExchangeRateRequestDto request);

    void delete(Long id);
}
