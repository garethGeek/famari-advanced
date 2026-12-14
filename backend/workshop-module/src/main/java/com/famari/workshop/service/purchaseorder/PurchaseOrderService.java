package com.famari.workshop.service.purchaseorder;

import com.famari.workshop.dto.purchaseorder.PurchaseOrderResponseDto;
import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Spare part purchase orders (PHP MaintenanceWorkflowController: purchaseOrdersIndex, purchaseOrderShow,
 * approvePurchaseOrder, cancelPurchaseOrder, markPurchaseOrderOrdered, receivePurchaseOrder).
 * Orders are raised automatically when an approved spare part request is short of stock.
 */
public interface PurchaseOrderService {

    Page<PurchaseOrderResponseDto> search(String search, PurchaseOrderStatus status, Long maintenanceRequestId,
                                          Pageable pageable);

    PurchaseOrderResponseDto getById(Long id);

    /** PENDING -> APPROVED. */
    PurchaseOrderResponseDto approve(Long id);

    /** PENDING or APPROVED -> CANCELLED; parts waiting on it go back to "requested". */
    PurchaseOrderResponseDto cancel(Long id);

    /** APPROVED -> ORDERED. */
    PurchaseOrderResponseDto markOrdered(Long id);

    /** APPROVED or ORDERED -> RECEIVED: adds the quantities to stock and allocates waiting part requests. */
    PurchaseOrderResponseDto receive(Long id);
}
