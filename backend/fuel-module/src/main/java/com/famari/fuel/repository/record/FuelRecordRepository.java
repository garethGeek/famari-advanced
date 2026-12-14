package com.famari.fuel.repository.record;

import com.famari.fuel.entity.record.FuelRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface FuelRecordRepository extends JpaRepository<FuelRecord, Long>, JpaSpecificationExecutor<FuelRecord> {

    /** List page: vehicle and driver fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"vehicle", "driver"})
    @NonNull
    Page<FuelRecord> findAll(@Nullable Specification<FuelRecord> spec, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = {"vehicle", "driver"})
    Optional<FuelRecord> findWithRelationsById(Long id);

    @Query("select coalesce(sum(f.totalCost), 0) from FuelRecord f")
    long sumTotalCost();

    @Query("select coalesce(sum(f.liters), 0) from FuelRecord f")
    long sumLiters();

    @Query("select coalesce(sum(f.totalCost), 0) from FuelRecord f where f.fuelDate >= :from")
    long sumTotalCostSince(@Param("from") LocalDate from);

    @Query("select avg(f.pricePerLiter) from FuelRecord f")
    Double averagePricePerLiter();
}
