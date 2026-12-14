package com.famari.accounting.entity.currency;

import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "currencies" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "currencies")
public class Currency extends BaseEntity {

    @Column(name = "currency_code", nullable = false, unique = true, length = 3)
    private String currencyCode;

    @Column(name = "currency_name", nullable = false, length = 100)
    private String currencyName;

    @Column(name = "symbol", nullable = false, length = 10)
    private String symbol;

    @Column(name = "is_base_currency", nullable = false)
    private Boolean isBaseCurrency = false;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
