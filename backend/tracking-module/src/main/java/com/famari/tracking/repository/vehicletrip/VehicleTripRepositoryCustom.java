package com.famari.tracking.repository.vehicletrip;

import com.famari.tracking.dto.vehicletrip.TripTotals;
import com.famari.tracking.entity.vehicletrip.VehicleTrip;
import org.springframework.data.jpa.domain.Specification;

/**
 * Aggregates over the same filters as the trips list.
 */
public interface VehicleTripRepositoryCustom {

    /** Count, total distance and total fuel of the trips matching the specification (one SQL query). */
    TripTotals totals(Specification<VehicleTrip> spec);
}
