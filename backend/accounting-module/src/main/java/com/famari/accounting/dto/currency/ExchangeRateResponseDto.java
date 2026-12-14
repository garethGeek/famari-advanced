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
public class ExchangeRateResponseDto {

    private Long id;
    private Long currencyId;
    private String currencyCode;
    private String currencyName;
    private LocalDate rateDate;
    private BigDecimal buyRate;
    private BigDecimal sellRate;
    private BigDecimal averageRate;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
