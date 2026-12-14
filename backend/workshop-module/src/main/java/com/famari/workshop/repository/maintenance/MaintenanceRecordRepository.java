package com.famari.workshop.repository.maintenance;

import com.famari.workshop.entity.maintenance.MaintenanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long>, JpaSpecificationExecutor<MaintenanceRecord> {

    /** Paged search with the vehicle loaded in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = "vehicle")
    Page<MaintenanceRecord> findAll(Specification<MaintenanceRecord> spec, Pageable pageable);

    @EntityGraph(attributePaths = "vehicle")
    Optional<MaintenanceRecord> findWithVehicleById(Long id);

    /** Upcoming services: next service date on/after the given day, soonest first (PHP WorkshopController::schedules). */
    @EntityGraph(attributePaths = "vehicle")
    List<MaintenanceRecord> findByNextServiceDateGreaterThanEqualOrderByNextServiceDateAsc(LocalDate date);

    long countByServiceDateGreaterThanEqual(LocalDate date);

    long countByNextServiceDateBetween(LocalDate from, LocalDate to);

    long countByNextServiceDateBefore(LocalDate date);

    @Query("select coalesce(sum(m.cost), 0) from MaintenanceRecord m")
    BigDecimal sumCost();
}
