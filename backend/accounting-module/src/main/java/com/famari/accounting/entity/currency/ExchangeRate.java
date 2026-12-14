package com.famari.accounting.entity.currency;

import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "exchange_rates" (ported from the PHP/MySQL schema).
 * <p>
 * The MySQL table only had id/created_at/updated_at; the columns below come from the PHP
 * ExchangeRate model ($fillable: currency_id, rate_date, buy_rate, sell_rate, average_rate, is_active).
 * A rate is the number of base-currency units for one unit of the currency (e.g. 1 USD = 2,500 TZS).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "exchange_rates",
    indexes = {
        @Index(name = "exchange_rates_currency_id_rate_date_index", columnList = "currency_id, rate_date")
    })
public class ExchangeRate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Column(name = "rate_date", nullable = false)
    private LocalDate rateDate;

    @Column(name = "buy_rate", nullable = false, precision = 18, scale = 6)
    private BigDecimal buyRate;

    @Column(name = "sell_rate", nullable = false, precision = 18, scale = 6)
    private BigDecimal sellRate;

    @Column(name = "average_rate", nullable = false, precision = 18, scale = 6)
    private BigDecimal averageRate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
