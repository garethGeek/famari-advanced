package com.famari.workshop.mapper.purchaseorder;

import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.dto.purchaseorder.PurchaseOrderItemResponseDto;
import com.famari.workshop.dto.purchaseorder.PurchaseOrderResponseDto;
import com.famari.workshop.entity.purchaseorder.PurchaseOrder;
import com.famari.workshop.entity.purchaseorder.PurchaseOrderSparePart;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import com.famari.workshop.mapper.request.EmployeeNames;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * PurchaseOrder -> DTOs. Requester, maintenance request and vehicle must be loaded (fetch graph or transaction).
 */
@Component
public class PurchaseOrderMapper {

    private static final String SYSTEM = "System";

    public PurchaseOrderResponseDto toDto(PurchaseOrder order) {
        Employee creator = order.getCreatedByEmployee();
        MaintenanceRequest request = order.getMaintenanceRequest();
        Vehicle vehicle = request == null ? null : request.getVehicle();
        PurchaseOrderStatus status = order.getStatus();
        return PurchaseOrderResponseDto.builder()
                .id(order.getId())
                .poNumber(order.getPoNumber())
                .status(status)
                .totalAmount(order.getTotalAmount())
                .supplierName(order.getSupplierName())
                .supplierContact(order.getSupplierContact())
                .notes(order.getNotes())
                .createdById(creator == null ? null : creator.getId())
                .createdByName(creator == null ? SYSTEM : EmployeeNames.fullName(creator))
                .maintenanceRequestId(request == null ? null : request.getId())
                .maintenanceRequestTitle(request == null ? null : request.getTitle())
                .maintenanceRequestDescription(request == null ? null : request.getDescription())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleMake(vehicle == null ? null : vehicle.getMake())
                .vehicleModel(vehicle == null ? null : vehicle.getModel())
                .approvedBy(order.getApprovedBy())
                .approvedAt(order.getApprovedAt())
                .orderedAt(order.getOrderedAt())
                .receivedAt(order.getReceivedAt())
                .canApprove(status == PurchaseOrderStatus.PENDING)
                .canCancel(status == PurchaseOrderStatus.PENDING || status == PurchaseOrderStatus.APPROVED)
                .canMarkOrdered(status == PurchaseOrderStatus.APPROVED)
                .canReceive(status == PurchaseOrderStatus.APPROVED || status == PurchaseOrderStatus.ORDERED)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public PurchaseOrderResponseDto toDetailDto(PurchaseOrder order, List<PurchaseOrderSparePart> lines) {
        PurchaseOrderResponseDto dto = toDto(order);
        dto.setItems(lines.stream().map(this::toItemDto).toList());
        return dto;
    }

    private PurchaseOrderItemResponseDto toItemDto(PurchaseOrderSparePart line) {
        SparePart part = line.getSparePart();
        return PurchaseOrderItemResponseDto.builder()
                .id(line.getId())
                .sparePartId(part == null ? null : part.getId())
                .sparePartName(part == null ? null : part.getName())
                .partNumber(part == null ? null : part.getPartNumber())
                .quantity(line.getQuantity())
                .unitPrice(line.getUnitPrice())
                .totalPrice(line.getTotalPrice())
                .currentStock(part == null ? null : part.getStockQuantity())
                .build();
    }
}
