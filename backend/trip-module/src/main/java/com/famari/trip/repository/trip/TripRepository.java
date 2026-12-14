package com.famari.trip.repository.trip;

import com.famari.trip.entity.trip.Trip;
import com.famari.trip.enums.trip.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long>, JpaSpecificationExecutor<Trip> {

    /** Paged search with vehicle, driver and customer loaded in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"vehicle", "driver", "customer"})
    Page<Trip> findAll(Specification<Trip> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"vehicle", "driver", "customer"})
    Optional<Trip> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"vehicle", "driver", "customer"})
    List<Trip> findByStatus(TripStatus status, Sort sort);

    @Query("select t.status as status, count(t) as trips, sum(t.totalCost) as totalCost, "
            + "sum(t.fuelCost) as fuelCost, sum(t.distance) as distance "
            + "from Trip t group by t.status")
    List<TripStatusTotals> totalsByStatus();

    @Query("select t.status as status, count(t) as trips, sum(t.totalCost) as totalCost, "
            + "sum(t.fuelCost) as fuelCost, sum(t.distance) as distance "
            + "from Trip t where t.customer.id = :customerId group by t.status")
    List<TripStatusTotals> totalsByStatusForCustomer(@Param("customerId") Long customerId);
}
