package com.famari.trip.repository.trip;

import com.famari.trip.enums.trip.TripStatus;

import java.math.BigDecimal;

/**
 * Projection: number of trips and summed amounts for one status.
 */
public interface TripStatusTotals {

    TripStatus getStatus();

    Long getTrips();

    BigDecimal getTotalCost();

    BigDecimal getFuelCost();

    BigDecimal getDistance();
}
