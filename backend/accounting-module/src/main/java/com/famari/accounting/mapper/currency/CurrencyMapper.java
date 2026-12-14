package com.famari.accounting.mapper.currency;

import com.famari.accounting.dto.currency.CurrencyResponseDto;
import com.famari.accounting.dto.currency.ExchangeRateResponseDto;
import com.famari.accounting.entity.currency.Currency;
import com.famari.accounting.entity.currency.ExchangeRate;
import com.famari.common.dto.LookupDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Currency / ExchangeRate -> DTOs. Call inside a transaction. */
@Component
public class CurrencyMapper {

    /** @param latest the currency's latest rate, or null */
    public CurrencyResponseDto toDto(Currency c, ExchangeRate latest) {
        boolean base = Boolean.TRUE.equals(c.getIsBaseCurrency());
        return CurrencyResponseDto.builder()
                .id(c.getId())
                .currencyCode(c.getCurrencyCode())
                .currencyName(c.getCurrencyName())
                .symbol(c.getSymbol())
                .isBaseCurrency(c.getIsBaseCurrency())
                .isActive(c.getIsActive())
                .latestRate(base ? BigDecimal.ONE : latest == null ? null : latest.getAverageRate())
                .latestRateDate(base || latest == null ? null : latest.getRateDate())
                .createdAt(c.getCreatedAt())
                .build();
    }

    /** "TZS - Tanzanian Shilling" with the code. */
    public LookupDto toLookup(Currency c) {
        return new LookupDto(c.getId(), c.getCurrencyCode() + " - " + c.getCurrencyName(), c.getCurrencyCode());
    }

    public ExchangeRateResponseDto toRateDto(ExchangeRate r) {
        Currency c = r.getCurrency();
        return ExchangeRateResponseDto.builder()
                .id(r.getId())
                .currencyId(c == null ? null : c.getId())
                .currencyCode(c == null ? null : c.getCurrencyCode())
                .currencyName(c == null ? null : c.getCurrencyName())
                .rateDate(r.getRateDate())
                .buyRate(r.getBuyRate())
                .sellRate(r.getSellRate())
                .averageRate(r.getAverageRate())
                .isActive(r.getIsActive())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
