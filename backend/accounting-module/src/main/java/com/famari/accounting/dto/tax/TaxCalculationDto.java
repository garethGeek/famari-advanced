package com.famari.accounting.dto.tax;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** PHP TaxConfiguration::calculateTax: amount * rate / 100. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxCalculationDto {

    private Long taxConfigurationId;
    private String taxCode;
    private BigDecimal taxRate;
    private BigDecimal baseAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
}
