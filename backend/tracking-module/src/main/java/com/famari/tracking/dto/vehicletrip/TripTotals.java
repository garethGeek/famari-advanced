package com.famari.tracking.dto.vehicletrip;

import java.math.BigDecimal;

/**
 * Raw aggregate of a trip query: count, sum of distance, sum of fuel (repository result).
 */
public record TripTotals(long count, BigDecimal distanceKm, BigDecimal fuelConsumed) {
}
