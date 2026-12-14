package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Fuel use (PHP stats: fuel_consumed, today_fuel_consumed, fuel_efficiency).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelStatsDto {

    /** Litres of fuel records dated today. */
    private BigDecimal consumedToday;
    /** Litres of fuel records dated this month. */
    private BigDecimal consumedThisMonth;
    /** Litres per 100 km this month: consumedThisMonth / trips.totalDistanceThisMonth * 100. */
    private BigDecimal efficiency;
}
