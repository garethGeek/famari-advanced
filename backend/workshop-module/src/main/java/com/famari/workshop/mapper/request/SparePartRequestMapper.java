package com.famari.workshop.mapper.request;

import com.famari.common.util.MoneyUtil;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.dto.request.SparePartRequestResponseDto;
import com.famari.workshop.entity.request.MaintenanceSparePartRequest;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus;
import org.springframework.stereotype.Component;

/**
 * MaintenanceSparePartRequest -> DTO. Spare part and approver must be loaded (fetch graph or transaction).
 */
@Component
public class SparePartRequestMapper {

    public SparePartRequestResponseDto toDto(MaintenanceSparePartRequest request) {
        SparePart part = request.getSparePart();
        Employee approver = request.getApprovedBy();
        int quantity = request.getQuantityRequested() == null ? 0 : request.getQuantityRequested();
        return SparePartRequestResponseDto.builder()
                .id(request.getId())
                .maintenanceRequestId(request.getMaintenanceRequest() == null ? null : request.getMaintenanceRequest().getId())
                .sparePartId(part == null ? null : part.getId())
                .sparePartName(part == null ? null : part.getName())
                .partNumber(part == null ? null : part.getPartNumber())
                .unitCost(part == null ? null : part.getUnitCost())
                .stockQuantity(part == null ? null : part.getStockQuantity())
                .quantityRequested(request.getQuantityRequested())
                .quantityApproved(request.getQuantityApproved())
                .quantityUsed(request.getQuantityUsed())
                .totalCost(part == null ? null : MoneyUtil.multiply(part.getUnitCost(), quantity))
                .estimatedCost(request.getEstimatedCost())
                .actualCost(request.getActualCost())
                .status(request.getStatus())
                .justification(request.getJustification())
                .requestedDate(request.getRequestedDate())
                .approvedDate(request.getApprovedDate())
                .approvedById(approver == null ? null : approver.getId())
                .approvedByName(approver == null ? null : EmployeeNames.fullName(approver))
                .approvalNotes(request.getApprovalNotes())
                .canDecide(request.getStatus() == MaintenanceSparePartRequestStatus.REQUESTED)
                .build();
    }
}
