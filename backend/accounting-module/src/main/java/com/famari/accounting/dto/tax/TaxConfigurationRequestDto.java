package com.famari.accounting.dto.tax;

import com.famari.accounting.enums.tax.TaxConfigurationTaxType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TaxConfigurationRequestDto {

    @NotBlank
    @Size(max = 255)
    private String taxName;

    @NotBlank
    @Size(max = 10)
    private String taxCode;

    @NotNull
    private TaxConfigurationTaxType taxType;

    /** Percentage, e.g. 18 for 18%. */
    @NotNull
    @DecimalMin("0.0000")
    @DecimalMax("100.0000")
    @Digits(integer = 3, fraction = 4)
    private BigDecimal taxRate;

    @Size(max = 2000)
    private String description;

    /** Tax payable/receivable account. */
    @NotNull
    private Long chartOfAccountId;

    private Boolean isActive;

    @NotNull
    private LocalDate effectiveDate;

    private LocalDate endDate;
}
