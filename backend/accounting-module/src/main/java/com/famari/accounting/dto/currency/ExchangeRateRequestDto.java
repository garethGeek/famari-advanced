package com.famari.accounting.dto.currency;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** Save the rates of one date (PHP AccountingController@updateExchangeRates). */
@Data
public class ExchangeRateRequestDto {

    @NotNull
    private LocalDate rateDate;

    @NotEmpty
    @Valid
    private List<ExchangeRateLineRequestDto> rates;
}
