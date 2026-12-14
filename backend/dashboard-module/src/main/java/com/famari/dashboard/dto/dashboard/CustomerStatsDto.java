package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Customers (PHP stats: total_customers, new_customers_month, customer_growth_rate).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerStatsDto {

    private long totalCustomers;
    private long newThisMonth;
    private long newLastMonth;
    /** (newThisMonth - newLastMonth) / newLastMonth * 100 (0 when there were none last month). */
    private BigDecimal growthRate;
}
