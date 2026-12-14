package com.famari.workshop.repository.request;

import com.famari.workshop.entity.request.MaintenanceSparePartRequest;
import com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceSparePartRequestRepository extends JpaRepository<MaintenanceSparePartRequest, Long>, JpaSpecificationExecutor<MaintenanceSparePartRequest> {

    /** Part requests of one maintenance request, with part and approver (detail screen). */
    @EntityGraph(attributePaths = {"sparePart", "approvedBy"})
    List<MaintenanceSparePartRequest> findByMaintenanceRequestIdOrderByIdAsc(Long maintenanceRequestId);

    /**
     * One part request with its maintenance request, vehicle and technician. The spare part stays lazy so the
     * workflow can read it with a row lock (SparePartRepository::findByIdForUpdate) and see the current stock.
     */
    @EntityGraph(attributePaths = {"maintenanceRequest", "maintenanceRequest.vehicle", "maintenanceRequest.assignedTo"})
    Optional<MaintenanceSparePartRequest> findDetailedById(Long id);

    /** Spare parts stay lazy: callers lock them with SparePartRepository::findByIdForUpdate before changing stock. */
    List<MaintenanceSparePartRequest> findByMaintenanceRequestIdAndStatusOrderByIdAsc(Long maintenanceRequestId,
                                                                                    MaintenanceSparePartRequestStatus status);

    boolean existsByMaintenanceRequestIdAndStatusIn(Long maintenanceRequestId,
                                                    Collection<MaintenanceSparePartRequestStatus> statuses);

    long countByStatus(MaintenanceSparePartRequestStatus status);
}
