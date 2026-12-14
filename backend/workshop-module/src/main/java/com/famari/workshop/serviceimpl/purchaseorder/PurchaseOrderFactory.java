package com.famari.workshop.serviceimpl.purchaseorder;

import com.famari.common.audit.AuditTrail;
import com.famari.common.util.MoneyUtil;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.entity.purchaseorder.PurchaseOrder;
import com.famari.workshop.entity.purchaseorder.PurchaseOrderSparePart;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import com.famari.workshop.repository.purchaseorder.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Raises the purchase order for a spare part that is short for a maintenance request
 * (PHP MaintenanceWorkflowController::createPurchaseOrder).
 */
@Component
@RequiredArgsConstructor
public class PurchaseOrderFactory {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderNumberGenerator numberGenerator;
    private final AuditTrail auditTrail;

    /** Joins the caller's transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public PurchaseOrder createForShortage(SparePart part, int quantity, MaintenanceRequest request, Employee createdBy) {
        BigDecimal unitPrice = MoneyUtil.round(part.getUnitCost());
        BigDecimal total = MoneyUtil.multiply(unitPrice, quantity);

        PurchaseOrder order = new PurchaseOrder();
        order.setPoNumber(numberGenerator.next());
        order.setCreatedByEmployee(createdBy);
        order.setStatus(PurchaseOrderStatus.PENDING);
        order.setTotalAmount(total);
        order.setSupplierName(part.getSupplier());
        order.setMaintenanceRequest(request);
        order.setNotes("Auto-generated for maintenance request #" + request.getId() + " - " + part.getName());

        PurchaseOrderSparePart line = new PurchaseOrderSparePart();
        line.setPurchaseOrder(order);
        line.setSparePart(part);
        line.setQuantity(quantity);
        line.setUnitPrice(unitPrice);
        line.setTotalPrice(total);
        order.getItems().add(line);

        purchaseOrderRepository.save(order);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("po_number", order.getPoNumber());
        details.put("maintenance_request_id", request.getId());
        details.put("spare_part_id", part.getId());
        details.put("quantity", quantity);
        details.put("total_amount", total);
        auditTrail.log("purchase_order.created", "PurchaseOrder", order.getId(), details);
        return order;
    }
}
