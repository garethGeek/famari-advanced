package com.famari.workshop.serviceimpl.request;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.StringUtil;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.dto.request.PartRequestDecisionDto;
import com.famari.workshop.dto.request.SparePartRequestResponseDto;
import com.famari.workshop.entity.purchaseorder.PurchaseOrder;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.request.MaintenanceSparePartRequest;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus;
import com.famari.workshop.mapper.request.SparePartRequestMapper;
import com.famari.workshop.repository.request.MaintenanceRequestRepository;
import com.famari.workshop.repository.request.MaintenanceSparePartRequestRepository;
import com.famari.workshop.repository.sparepart.SparePartRepository;
import com.famari.workshop.service.request.MaintenanceRequestWorkflow;
import com.famari.workshop.service.request.PartRequestService;
import com.famari.workshop.service.request.WorkflowResult;
import com.famari.workshop.serviceimpl.purchaseorder.PurchaseOrderFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartRequestServiceImpl implements PartRequestService {

    /** Request statuses that move to PARTS_REQUESTED while an ordered part is awaited. */
    private static final Set<MaintenanceRequestStatus> WAIT_FOR_PARTS_FROM = EnumSet.of(
            MaintenanceRequestStatus.INSPECTING, MaintenanceRequestStatus.APPROVED, MaintenanceRequestStatus.IN_PROGRESS);

    private final MaintenanceSparePartRequestRepository partRequestRepository;
    private final MaintenanceRequestRepository requestRepository;
    private final SparePartRepository sparePartRepository;
    private final SparePartRequestMapper partRequestMapper;
    private final PurchaseOrderFactory purchaseOrderFactory;
    private final WorkshopStaffDirectory staffDirectory;
    private final MaintenanceSmsNotifier smsNotifier;
    private final AuditTrail auditTrail;

    @Override
    @Transactional
    public WorkflowResult<SparePartRequestResponseDto> approve(Long partRequestId, PartRequestDecisionDto request) {
        MaintenanceSparePartRequest partRequest = findOpen(partRequestId, "approved");
        MaintenanceRequest maintenance = partRequest.getMaintenanceRequest();
        SparePart part = sparePartRepository.findByIdForUpdate(partRequest.getSparePart().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Spare part", partRequest.getSparePart().getId()));
        Employee approver = staffDirectory.currentEmployee().orElse(null);
        int requested = partRequest.getQuantityRequested();
        int stock = part.getStockQuantity();
        String notes = request == null ? null : StringUtil.trimToNull(request.getNotes());
        if (notes != null) {
            partRequest.setApprovalNotes(notes);
        }
        if (partRequest.getEstimatedCost() == null) {
            partRequest.setEstimatedCost(MoneyUtil.multiply(part.getUnitCost(), requested));
        }

        if (requested > stock) {
            // Not enough stock: order the shortfall (at least the minimum stock level) and wait for delivery.
            int orderQuantity = Math.max(requested - stock, part.getMinimumStock());
            PurchaseOrder order = purchaseOrderFactory.createForShortage(part, orderQuantity, maintenance, approver);
            partRequest.setStatus(MaintenanceSparePartRequestStatus.ORDERED);
            partRequestRepository.save(partRequest);
            if (WAIT_FOR_PARTS_FROM.contains(maintenance.getStatus())) {
                maintenance.setStatus(MaintenanceRequestStatus.PARTS_REQUESTED);
                requestRepository.save(maintenance);
            }

            Map<String, Object> details = decisionDetails(partRequest, part);
            details.put("purchase_order_id", order.getId());
            details.put("po_number", order.getPoNumber());
            details.put("order_quantity", orderQuantity);
            details.put("available_stock", stock);
            auditTrail.log("spare_part_request.pending_purchase", "MaintenanceSparePartRequest", partRequest.getId(), details);

            smsNotifier.partsShortage(part);
            return new WorkflowResult<>(partRequestMapper.toDto(partRequest),
                    "Insufficient stock. Purchase order " + order.getPoNumber() + " created for " + orderQuantity
                            + " units. Available stock: " + stock);
        }

        partRequest.setStatus(MaintenanceSparePartRequestStatus.APPROVED);
        partRequest.setQuantityApproved(requested);
        partRequest.setApprovedDate(DateUtil.now());
        partRequest.setApprovedBy(approver);
        part.setStockQuantity(stock - requested);
        sparePartRepository.save(part);
        partRequestRepository.save(partRequest);
        auditTrail.log("spare_part_request.approved", "MaintenanceSparePartRequest", partRequest.getId(),
                decisionDetails(partRequest, part));

        if (part.getStockQuantity() <= part.getMinimumStock()) {
            smsNotifier.partsShortage(part);
        }
        SmsOutcome sms = smsNotifier.partsApproved(maintenance.getAssignedTo(), maintenance);
        String message;
        if (!sms.attempted()) {
            message = "Parts approved and allocated successfully.";
        } else if (sms.success()) {
            message = "Parts approved and allocated successfully. SMS notification sent to technician.";
        } else {
            message = "Parts approved and allocated successfully, but SMS notification failed: " + sms.error();
        }
        return new WorkflowResult<>(partRequestMapper.toDto(partRequest), message);
    }

    @Override
    @Transactional
    public SparePartRequestResponseDto reject(Long partRequestId, PartRequestDecisionDto request) {
        MaintenanceSparePartRequest partRequest = findOpen(partRequestId, "rejected");
        String notes = request == null ? null : StringUtil.trimToNull(request.getNotes());
        if (notes != null) {
            partRequest.setApprovalNotes(notes);
        }
        partRequest.setStatus(MaintenanceSparePartRequestStatus.REJECTED);
        partRequestRepository.save(partRequest);
        auditTrail.log("spare_part_request.rejected", "MaintenanceSparePartRequest", partRequest.getId(),
                decisionDetails(partRequest, partRequest.getSparePart()));
        return partRequestMapper.toDto(partRequest);
    }

    /** A part request still waiting for a decision, on a maintenance request that is not closed. */
    private MaintenanceSparePartRequest findOpen(Long id, String action) {
        MaintenanceSparePartRequest partRequest = partRequestRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Spare part request", id));
        if (partRequest.getStatus() != MaintenanceSparePartRequestStatus.REQUESTED) {
            throw new InvalidStateException("Only requested parts can be " + action + ". Current status: "
                    + StringUtil.humanize(partRequest.getStatus().name()) + ".");
        }
        MaintenanceRequestStatus requestStatus = partRequest.getMaintenanceRequest().getStatus();
        if (MaintenanceRequestWorkflow.CLOSED.contains(requestStatus)) {
            throw new InvalidStateException("The maintenance request is " + StringUtil.humanize(requestStatus.name())
                    + "; its parts can no longer be " + action + ".");
        }
        return partRequest;
    }

    private static Map<String, Object> decisionDetails(MaintenanceSparePartRequest partRequest, SparePart part) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("maintenance_request_id", partRequest.getMaintenanceRequest().getId());
        details.put("spare_part_id", part.getId());
        details.put("quantity_requested", partRequest.getQuantityRequested());
        details.put("stock_after", part.getStockQuantity());
        details.put("approval_notes", partRequest.getApprovalNotes());
        return details;
    }
}
