package com.famari.accounting.service.currency;

import com.famari.accounting.dto.currency.CurrencyRequestDto;
import com.famari.accounting.dto.currency.CurrencyResponseDto;
import com.famari.common.dto.LookupDto;

import java.util.List;

/** Currencies (PHP AccountingController@currencyManagement; Currency model). */
public interface CurrencyService {

    /** All currencies by code, each with its latest exchange rate. */
    List<CurrencyResponseDto> list(Boolean isActive);

    /** Active currencies for dropdowns (code = currency code). */
    List<LookupDto> lookup();

    CurrencyResponseDto getById(Long id);

    CurrencyResponseDto create(CurrencyRequestDto request);

    CurrencyResponseDto update(Long id, CurrencyRequestDto request);

    void delete(Long id);
}
