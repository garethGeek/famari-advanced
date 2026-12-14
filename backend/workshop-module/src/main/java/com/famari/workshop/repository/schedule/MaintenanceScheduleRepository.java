package com.famari.workshop.repository.schedule;

import com.famari.workshop.entity.schedule.MaintenanceSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaintenanceScheduleRepository extends JpaRepository<MaintenanceSchedule, Long>, JpaSpecificationExecutor<MaintenanceSchedule> {

    /** Paged search with the vehicle loaded in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = "vehicle")
    Page<MaintenanceSchedule> findAll(Specification<MaintenanceSchedule> spec, Pageable pageable);

    @EntityGraph(attributePaths = "vehicle")
    Optional<MaintenanceSchedule> findWithVehicleById(Long id);
}
