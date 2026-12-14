package com.famari.workshop.repository.purchaseorder;

import com.famari.workshop.entity.purchaseorder.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long>, JpaSpecificationExecutor<PurchaseOrder> {

    /** Paged search with the requester and maintenance request loaded in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"createdByEmployee", "maintenanceRequest", "maintenanceRequest.vehicle"})
    Page<PurchaseOrder> findAll(Specification<PurchaseOrder> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"createdByEmployee", "maintenanceRequest", "maintenanceRequest.vehicle"})
    Optional<PurchaseOrder> findDetailedById(Long id);

    /** Last number of a month, e.g. prefix "PO-202612-". */
    Optional<PurchaseOrder> findTopByPoNumberStartingWithOrderByPoNumberDesc(String prefix);

    List<PurchaseOrder> findByMaintenanceRequestIdOrderByIdDesc(Long maintenanceRequestId);
}
