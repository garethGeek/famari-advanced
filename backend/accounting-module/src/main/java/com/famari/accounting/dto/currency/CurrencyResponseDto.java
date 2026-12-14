package com.famari.accounting.dto.currency;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyResponseDto {

    private Long id;
    private String currencyCode;
    private String currencyName;
    private String symbol;
    private Boolean isBaseCurrency;
    private Boolean isActive;
    /** Latest average rate to the base currency (1 for the base currency). */
    private BigDecimal latestRate;
    private LocalDate latestRateDate;
    private LocalDateTime createdAt;
}
