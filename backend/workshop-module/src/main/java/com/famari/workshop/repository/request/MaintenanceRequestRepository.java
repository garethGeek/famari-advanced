package com.famari.workshop.repository.request;

import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long>, JpaSpecificationExecutor<MaintenanceRequest> {

    /** Paged search with vehicle and technician loaded in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"vehicle", "assignedTo"})
    Page<MaintenanceRequest> findAll(Specification<MaintenanceRequest> spec, Pageable pageable);

    /** Unpaged search (lookups) with the vehicle loaded. */
    @Override
    @EntityGraph(attributePaths = "vehicle")
    List<MaintenanceRequest> findAll(Specification<MaintenanceRequest> spec, Sort sort);

    @EntityGraph(attributePaths = {"vehicle", "assignedTo"})
    Optional<MaintenanceRequest> findDetailedById(Long id);

    long countByStatus(MaintenanceRequestStatus status);

    long countByStatusIn(Collection<MaintenanceRequestStatus> statuses);
}
