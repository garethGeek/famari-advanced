package com.famari.tracking.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Estimated fuel cost of the trips started in one month.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyCostDto {

    /** "2026-11". */
    private String yearMonth;
    /** "Nov 2026". */
    private String month;
    private BigDecimal fuel;
    private BigDecimal cost;
}
