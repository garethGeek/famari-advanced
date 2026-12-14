package com.famari.tracking.repository.vehicletrip;

import com.famari.tracking.dto.vehicletrip.TripTotals;
import com.famari.tracking.entity.vehicletrip.VehicleTrip;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class VehicleTripRepositoryCustomImpl implements VehicleTripRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public TripTotals totals(Specification<VehicleTrip> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<VehicleTrip> root = query.from(VehicleTrip.class);
        Expression<Long> count = cb.count(root);
        Expression<BigDecimal> distance = cb.sum(root.<BigDecimal>get("distanceKm"));
        Expression<BigDecimal> fuel = cb.sum(root.<BigDecimal>get("fuelConsumed"));
        query.multiselect(count.alias("c"), distance.alias("d"), fuel.alias("f"));
        Predicate predicate = spec == null ? null : spec.toPredicate(root, query, cb);
        if (predicate != null) {
            query.where(predicate);
        }
        Tuple row = entityManager.createQuery(query).getSingleResult();
        Long c = row.get("c", Long.class);
        BigDecimal d = row.get("d", BigDecimal.class);
        BigDecimal f = row.get("f", BigDecimal.class);
        return new TripTotals(c == null ? 0 : c, d == null ? BigDecimal.ZERO : d, f == null ? BigDecimal.ZERO : f);
    }
}
