package com.famari.accounting.dto.tax;

import com.famari.accounting.enums.tax.TaxConfigurationTaxType;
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
public class TaxConfigurationResponseDto {

    private Long id;
    private String taxName;
    private String taxCode;
    private TaxConfigurationTaxType taxType;
    private BigDecimal taxRate;
    private String description;
    private Long chartOfAccountId;
    private String chartOfAccountCode;
    private String chartOfAccountName;
    private Boolean isActive;
    private LocalDate effectiveDate;
    private LocalDate endDate;
    /** Active, already effective and not ended today (PHP scopeActive). */
    private boolean effective;
    private LocalDateTime createdAt;
}
