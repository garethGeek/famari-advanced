package com.famari.workshop.repository.purchaseorder;

import com.famari.workshop.entity.purchaseorder.PurchaseOrderSparePart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderSparePartRepository extends JpaRepository<PurchaseOrderSparePart, Long>, JpaSpecificationExecutor<PurchaseOrderSparePart> {

    /** Lines of one order with their spare part. */
    @EntityGraph(attributePaths = "sparePart")
    List<PurchaseOrderSparePart> findByPurchaseOrderIdOrderByIdAsc(Long purchaseOrderId);
}
