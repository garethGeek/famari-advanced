package com.famari.dashboard.repository.dashboard;

import com.famari.dashboard.util.DateRange;
import com.famari.trip.enums.trip.TripStatus;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

/**
 * Trip aggregates for the dashboard (entity Trip). Periods use the trip's creation time, as the PHP dashboard does.
 */
@Repository
public class TripStatsRepository extends AggregateQuerySupport {

    /** Count, total cost and distance of trips. */
    public record TripTotals(long count, BigDecimal totalCost, BigDecimal distance) {
    }

    public long countByStatus(Collection<TripStatus> statuses) {
        return count("select count(t) from Trip t where t.status in :statuses", Map.of("statuses", statuses));
    }

    /** Trips with one of the statuses, created within the period. */
    public TripTotals totals(Collection<TripStatus> statuses, DateRange createdIn) {
        Object[] r = row("""
                select count(t), coalesce(sum(t.totalCost), 0), coalesce(sum(t.distance), 0)
                from Trip t
                where t.status in :statuses
                  and t.createdAt >= :periodStart and t.createdAt < :periodEnd
                """, Map.of(
                "statuses", statuses,
                "periodStart", createdIn.startInclusive(),
                "periodEnd", createdIn.endExclusive()));
        return new TripTotals(toLong(r[0]), toBigDecimal(r[1]), toBigDecimal(r[2]));
    }
}
