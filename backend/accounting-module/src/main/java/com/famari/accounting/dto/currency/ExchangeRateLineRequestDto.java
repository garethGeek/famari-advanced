package com.famari.accounting.dto.currency;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExchangeRateLineRequestDto {

    @NotNull
    private Long currencyId;

    /** Base-currency units for one unit of the currency (stored as the average rate). */
    @NotNull
    @DecimalMin(value = "0.000001", message = "must be greater than zero")
    @Digits(integer = 12, fraction = 6)
    private BigDecimal rate;

    /** Optional; defaults to rate. */
    @DecimalMin(value = "0.000001", message = "must be greater than zero")
    @Digits(integer = 12, fraction = 6)
    private BigDecimal buyRate;

    /** Optional; defaults to rate. */
    @DecimalMin(value = "0.000001", message = "must be greater than zero")
    @Digits(integer = 12, fraction = 6)
    private BigDecimal sellRate;
}
