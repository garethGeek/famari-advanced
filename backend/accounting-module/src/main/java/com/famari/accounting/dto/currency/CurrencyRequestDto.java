package com.famari.accounting.dto.currency;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CurrencyRequestDto {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter currency code")
    private String currencyCode;

    @NotBlank
    @Size(max = 100)
    private String currencyName;

    @NotBlank
    @Size(max = 10)
    private String symbol;

    private Boolean isBaseCurrency;

    private Boolean isActive;
}
