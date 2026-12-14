package com.famari.workshop.serviceimpl.purchaseorder;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.security.AuthenticatedUser;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.DateUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.workshop.dto.purchaseorder.PurchaseOrderResponseDto;
import com.famari.workshop.entity.purchaseorder.PurchaseOrder;
import com.famari.workshop.entity.purchaseorder.PurchaseOrderSparePart;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.request.MaintenanceSparePartRequest;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus;
import com.famari.workshop.mapper.purchaseorder.PurchaseOrderMapper;
import com.famari.workshop.repository.purchaseorder.PurchaseOrderRepository;
import com.famari.workshop.repository.purchaseorder.PurchaseOrderSparePartRepository;
import com.famari.workshop.repository.request.MaintenanceRequestRepository;
import com.famari.workshop.repository.request.MaintenanceSparePartRequestRepository;
import com.famari.workshop.repository.sparepart.SparePartRepository;
import com.famari.workshop.service.purchaseorder.PurchaseOrderService;
import com.famari.workshop.serviceimpl.request.MaintenanceSmsNotifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private static final DateTimeFormatter NOTE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<PurchaseOrderStatus> CANCELLABLE = EnumSet.of(PurchaseOrderStatus.PENDING, PurchaseOrderStatus.APPROVED);
    private static final Set<PurchaseOrderStatus> RECEIVABLE = EnumSet.of(PurchaseOrderStatus.APPROVED, PurchaseOrderStatus.ORDERED);

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderSparePartRepository lineRepository;
    private final SparePartRepository sparePartRepository;
    private final MaintenanceRequestRepository requestRepository;
    private final MaintenanceSparePartRequestRepository partRequestRepository;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final MaintenanceSmsNotifier smsNotifier;
    private final LoggedUser loggedUser;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<PurchaseOrderResponseDto> search(String search, PurchaseOrderStatus status, Long maintenanceRequestId,
                                                 Pageable pageable) {
        Specification<PurchaseOrder> spec = Specification
                .where(SpecificationUtil.<PurchaseOrder>search(search, "poNumber", "supplierName", "notes"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("maintenanceRequest.id", maintenanceRequestId));
        return purchaseOrderRepository.findAll(spec, pageable).map(purchaseOrderMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOrderResponseDto getById(Long id) {
        return detail(find(id));
    }

    @Override
    @Transactional
    public PurchaseOrderResponseDto approve(Long id) {
        PurchaseOrder order = find(id);
        if (order.getStatus() != PurchaseOrderStatus.PENDING) {
            throw new InvalidStateException("Purchase order cannot be approved in current status.");
        }
        order.setStatus(PurchaseOrderStatus.APPROVED);
        order.setApprovedBy(currentUserName());
        order.setApprovedAt(DateUtil.now());
        purchaseOrderRepository.save(order);
        auditTrail.log("purchase_order.approved", "PurchaseOrder", order.getId(), Map.of("po_number", order.getPoNumber()));
        return detail(order);
    }

    @Override
    @Transactional
    public PurchaseOrderResponseDto cancel(Long id) {
        PurchaseOrder order = find(id);
        if (!CANCELLABLE.contains(order.getStatus())) {
            throw new InvalidStateException("Purchase order cannot be cancelled in current status.");
        }
        PurchaseOrderStatus before = order.getStatus();
        String line = "Cancelled by " + currentUserName() + " on " + DateUtil.now().format(NOTE_TIME);
        order.setNotes(StringUtil.hasText(order.getNotes()) ? order.getNotes() + "\n" + line : line);
        order.setStatus(PurchaseOrderStatus.CANCELLED);
        purchaseOrderRepository.save(order);

        int released = releaseWaitingParts(order);
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("po_number", order.getPoNumber());
        details.put("previous_status", before);
        details.put("part_requests_returned_to_requested", released);
        auditTrail.log("purchase_order.cancelled", "PurchaseOrder", order.getId(), details);
        return detail(order);
    }

    @Override
    @Transactional
    public PurchaseOrderResponseDto markOrdered(Long id) {
        PurchaseOrder order = find(id);
        if (order.getStatus() != PurchaseOrderStatus.APPROVED) {
            throw new InvalidStateException("Purchase order must be approved first.");
        }
        order.setStatus(PurchaseOrderStatus.ORDERED);
        order.setOrderedAt(DateUtil.now());
        purchaseOrderRepository.save(order);
        auditTrail.log("purchase_order.ordered", "PurchaseOrder", order.getId(), Map.of("po_number", order.getPoNumber()));
        return detail(order);
    }

    @Override
    @Transactional
    public PurchaseOrderResponseDto receive(Long id) {
        PurchaseOrder order = find(id);
        if (!RECEIVABLE.contains(order.getStatus())) {
            throw new InvalidStateException("Purchase order cannot be received in current status.");
        }
        order.setStatus(PurchaseOrderStatus.RECEIVED);
        order.setReceivedAt(DateUtil.now());

        // Add the delivered quantities to stock (row locks taken in part-id order).
        Map<Long, Integer> received = new LinkedHashMap<>();
        order.getItems().stream()
                .sorted(Comparator.comparing(l -> l.getSparePart().getId()))
                .forEach(l -> {
                    SparePart part = lockPart(l.getSparePart().getId());
                    part.setStockQuantity(part.getStockQuantity() + l.getQuantity());
                    received.merge(part.getId(), l.getQuantity(), Integer::sum);
                });
        purchaseOrderRepository.save(order);

        int allocated = allocateWaitingParts(order);
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("po_number", order.getPoNumber());
        details.put("received", received);
        details.put("part_requests_allocated", allocated);
        auditTrail.log("purchase_order.received", "PurchaseOrder", order.getId(), details);
        return detail(order);
    }

    /**
     * Gives the stock to the linked maintenance request's parts that were waiting for an order; when nothing
     * is left waiting, a request in PARTS_REQUESTED becomes APPROVED (PHP receivePurchaseOrder).
     */
    private int allocateWaitingParts(PurchaseOrder order) {
        MaintenanceRequest request = order.getMaintenanceRequest();
        if (request == null) {
            return 0;
        }
        List<MaintenanceSparePartRequest> waiting = partRequestRepository
                .findByMaintenanceRequestIdAndStatusOrderByIdAsc(request.getId(), MaintenanceSparePartRequestStatus.ORDERED);
        int allocated = 0;
        boolean allAvailable = true;
        for (MaintenanceSparePartRequest partRequest : waiting) {
            SparePart part = lockPart(partRequest.getSparePart().getId());
            int quantity = partRequest.getQuantityRequested();
            if (part.getStockQuantity() >= quantity) {
                part.setStockQuantity(part.getStockQuantity() - quantity);
                partRequest.setStatus(MaintenanceSparePartRequestStatus.APPROVED);
                partRequest.setQuantityApproved(quantity);
                partRequest.setApprovedDate(DateUtil.now());
                partRequest.setApprovalNotes(appendLine(partRequest.getApprovalNotes(),
                        "Allocated on receipt of purchase order " + order.getPoNumber()));
                allocated++;
            } else {
                allAvailable = false;
            }
        }
        partRequestRepository.saveAll(waiting);
        if (allAvailable && request.getStatus() == MaintenanceRequestStatus.PARTS_REQUESTED) {
            request.setStatus(MaintenanceRequestStatus.APPROVED);
            requestRepository.save(request);
        }
        if (allocated > 0) {
            smsNotifier.partsApproved(request.getAssignedTo(), request);
        }
        return allocated;
    }

    /**
     * After a cancellation, the linked request's parts that waited for this order go back to REQUESTED so they
     * can be decided again; a request left with nothing on order returns to IN_PROGRESS.
     */
    private int releaseWaitingParts(PurchaseOrder order) {
        MaintenanceRequest request = order.getMaintenanceRequest();
        if (request == null) {
            return 0;
        }
        Set<Long> partIds = order.getItems().stream()
                .map(l -> l.getSparePart().getId())
                .collect(Collectors.toSet());
        List<MaintenanceSparePartRequest> waiting = partRequestRepository
                .findByMaintenanceRequestIdAndStatusOrderByIdAsc(request.getId(), MaintenanceSparePartRequestStatus.ORDERED);
        int released = 0;
        for (MaintenanceSparePartRequest partRequest : waiting) {
            if (partIds.contains(partRequest.getSparePart().getId())) {
                partRequest.setStatus(MaintenanceSparePartRequestStatus.REQUESTED);
                partRequest.setApprovalNotes(appendLine(partRequest.getApprovalNotes(),
                        "Purchase order " + order.getPoNumber() + " was cancelled"));
                released++;
            }
        }
        partRequestRepository.saveAll(waiting);
        boolean stillWaiting = released < waiting.size();
        if (!stillWaiting && request.getStatus() == MaintenanceRequestStatus.PARTS_REQUESTED) {
            request.setStatus(MaintenanceRequestStatus.IN_PROGRESS);
            requestRepository.save(request);
        }
        return released;
    }

    private SparePart lockPart(Long id) {
        return sparePartRepository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Spare part", id));
    }

    private PurchaseOrder find(Long id) {
        return purchaseOrderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order", id));
    }

    private PurchaseOrderResponseDto detail(PurchaseOrder order) {
        List<PurchaseOrderSparePart> lines = lineRepository.findByPurchaseOrderIdOrderByIdAsc(order.getId());
        return purchaseOrderMapper.toDetailDto(order, lines);
    }

    private String currentUserName() {
        return loggedUser.getInfo().map(AuthenticatedUser::name).filter(StringUtil::hasText).orElse("System");
    }

    private static String appendLine(String text, String line) {
        return StringUtil.hasText(text) ? text + "\n" + line : line;
    }
}
