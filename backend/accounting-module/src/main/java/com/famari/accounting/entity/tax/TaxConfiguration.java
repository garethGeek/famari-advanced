package com.famari.accounting.entity.tax;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.enums.tax.TaxConfigurationTaxType;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "tax_configurations" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tax_configurations",
    indexes = {
        @Index(name = "tax_configurations_chart_of_account_id_foreign", columnList = "chart_of_account_id")
    })
public class TaxConfiguration extends BaseEntity {

    @Column(name = "tax_name", nullable = false, length = 255)
    private String taxName;

    @Column(name = "tax_code", nullable = false, unique = true, length = 10)
    private String taxCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "tax_type", nullable = false, length = 50)
    private TaxConfigurationTaxType taxType;

    /** Percentage (18.0000 = 18%), as PHP TaxConfiguration::calculateTax uses it. Widened from MySQL decimal(5,4), which cannot hold 18. */
    @Column(name = "tax_rate", nullable = false, precision = 7, scale = 4)
    private BigDecimal taxRate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chart_of_account_id", nullable = false)
    private ChartOfAccount chartOfAccount;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "end_date")
    private LocalDate endDate;
}
