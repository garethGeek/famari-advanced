package com.famari.fuel.dto.station;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Summary cards of the PHP fuel stations page (active stations).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelStationSummaryDto {

    private long totalStations;
    /** Average over active stations with a diesel price above 0 (3 decimals). */
    private BigDecimal averageDieselPrice;
    private BigDecimal averagePetrolPrice;
    /** Number of different brands among active stations. */
    private long brands;
}
