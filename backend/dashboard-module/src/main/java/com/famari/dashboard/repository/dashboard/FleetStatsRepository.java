package com.famari.dashboard.repository.dashboard;

import com.famari.fleet.enums.driver.DriverStatus;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.trip.enums.trip.TripStatus;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/**
 * Vehicle and driver aggregates for the dashboard (entities Vehicle, Driver, Trip).
 */
@Repository
public class FleetStatsRepository extends AggregateQuerySupport {

    /** Number of vehicles per status; statuses without vehicles are absent. */
    public Map<VehicleStatus, Long> countVehiclesByStatus() {
        Map<VehicleStatus, Long> counts = new EnumMap<>(VehicleStatus.class);
        for (Object[] r : rows("select v.status, count(v) from Vehicle v group by v.status", Map.of())) {
            if (r[0] != null) {
                counts.put((VehicleStatus) r[0], toLong(r[1]));
            }
        }
        return counts;
    }

    /** Vehicles whose insurance, fitness or registration expiry is on or before the given date (expired ones included). */
    public long countVehiclesWithDocumentsExpiringBy(LocalDate limit) {
        return count("""
                select count(v) from Vehicle v
                where v.insuranceExpiry <= :expiryLimit
                   or v.fitnessExpiry <= :expiryLimit
                   or v.registrationExpiry <= :expiryLimit
                """, Map.of("expiryLimit", limit));
    }

    public long countDrivers() {
        return count("select count(d) from Driver d");
    }

    public long countDriversByStatus(DriverStatus status) {
        return count("select count(d) from Driver d where d.status = :status", Map.of("status", status));
    }

    /** Distinct drivers assigned to trips with one of the given statuses. */
    public long countDistinctDriversOnTrips(Collection<TripStatus> statuses) {
        return count("select count(distinct t.driver.id) from Trip t where t.status in :statuses",
                Map.of("statuses", statuses));
    }
}
