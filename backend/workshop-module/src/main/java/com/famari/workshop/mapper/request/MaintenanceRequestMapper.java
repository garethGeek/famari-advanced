package com.famari.workshop.mapper.request;

import com.famari.common.dto.LookupDto;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.dto.request.MaintenanceRequestResponseDto;
import com.famari.workshop.dto.request.RelatedPurchaseOrderDto;
import com.famari.workshop.dto.request.SparePartRequestResponseDto;
import com.famari.workshop.entity.purchaseorder.PurchaseOrder;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import com.famari.workshop.service.request.MaintenanceRequestWorkflow;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MaintenanceRequest -> DTOs. Vehicle and technician must be loaded (fetch graph or transaction).
 */
@Component
public class MaintenanceRequestMapper {

    /** List row: no child collections. */
    public MaintenanceRequestResponseDto toDto(MaintenanceRequest request) {
        Vehicle vehicle = request.getVehicle();
        Employee technician = request.getAssignedTo();
        MaintenanceRequestStatus status = request.getStatus();
        return MaintenanceRequestResponseDto.builder()
                .id(request.getId())
                .title(request.getTitle())
                .description(request.getDescription())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleMake(vehicle == null ? null : vehicle.getMake())
                .vehicleModel(vehicle == null ? null : vehicle.getModel())
                .vehicleYear(vehicle == null ? null : vehicle.getYear())
                .vehicleChassisNumber(vehicle == null ? null : vehicle.getChassisNumber())
                .requestedBy(request.getRequestedBy())
                .assignedToId(technician == null ? null : technician.getId())
                .assignedToName(EmployeeNames.fullName(technician))
                .assignedToPhone(technician == null ? null : technician.getPhone())
                .priority(request.getPriority())
                .maintenanceType(request.getMaintenanceType())
                .status(status)
                .requestedDate(request.getRequestedDate())
                .scheduledDate(request.getScheduledDate())
                .startedDate(request.getStartedDate())
                .completedDate(request.getCompletedDate())
                .estimatedHours(request.getEstimatedHours())
                .actualHours(request.getActualHours())
                .notes(request.getNotes())
                .initialDiagnosis(request.getInitialDiagnosis())
                .finalReport(request.getFinalReport())
                .estimatedCost(request.getEstimatedCost())
                .actualCost(request.getActualCost())
                .currentMileage(request.getCurrentMileage())
                .canAssignTechnician(MaintenanceRequestWorkflow.CAN_ASSIGN.contains(status))
                .canUpdateDiagnosis(MaintenanceRequestWorkflow.CAN_DIAGNOSE.contains(status) && technician != null)
                .canRequestParts(MaintenanceRequestWorkflow.CAN_REQUEST_PARTS.contains(status))
                .canComplete(MaintenanceRequestWorkflow.CAN_COMPLETE.contains(status))
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }

    /** Detail: with spare part requests and the purchase orders raised for it. */
    public MaintenanceRequestResponseDto toDetailDto(MaintenanceRequest request,
                                                     List<SparePartRequestResponseDto> parts,
                                                     List<PurchaseOrder> purchaseOrders) {
        MaintenanceRequestResponseDto dto = toDto(request);
        dto.setSparePartRequests(parts);
        dto.setPurchaseOrders(purchaseOrders.stream()
                .map(po -> RelatedPurchaseOrderDto.builder()
                        .id(po.getId())
                        .poNumber(po.getPoNumber())
                        .status(po.getStatus())
                        .totalAmount(po.getTotalAmount())
                        .createdAt(po.getCreatedAt())
                        .build())
                .toList());
        return dto;
    }

    /** Dropdown: "Title (T 123 ABC)", code "#id". */
    public LookupDto toLookup(MaintenanceRequest request) {
        Vehicle vehicle = request.getVehicle();
        String name = vehicle == null ? request.getTitle() : request.getTitle() + " (" + vehicle.getRegistrationNumber() + ")";
        return new LookupDto(request.getId(), name, "#" + request.getId());
    }
}
