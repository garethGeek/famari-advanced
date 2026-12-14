package com.famari.workshop.dto.request;

import com.famari.workshop.enums.request.MaintenanceRequestMaintenanceType;
import com.famari.workshop.enums.request.MaintenanceRequestPriority;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Maintenance request. The detail endpoint also fills sparePartRequests and purchaseOrders;
 * the can* flags tell the screen which workflow actions the current status allows.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequestResponseDto {

    private Long id;
    private String title;
    private String description;

    private Long vehicleId;
    private String vehicleRegistrationNumber;
    private String vehicleMake;
    private String vehicleModel;
    private Integer vehicleYear;
    private String vehicleChassisNumber;

    private String requestedBy;
    private Long assignedToId;
    private String assignedToName;
    private String assignedToPhone;

    private MaintenanceRequestPriority priority;
    private MaintenanceRequestMaintenanceType maintenanceType;
    private MaintenanceRequestStatus status;

    private LocalDateTime requestedDate;
    private LocalDateTime scheduledDate;
    private LocalDateTime startedDate;
    private LocalDateTime completedDate;
    private BigDecimal estimatedHours;
    private BigDecimal actualHours;
    private String notes;
    /** Technician diagnosis (PHP "diagnosis"). */
    private String initialDiagnosis;
    /** Completion notes (PHP "completion_notes"). */
    private String finalReport;
    private BigDecimal estimatedCost;
    /** Final cost (PHP "final_cost"). */
    private BigDecimal actualCost;
    private Integer currentMileage;

    private boolean canAssignTechnician;
    private boolean canUpdateDiagnosis;
    private boolean canRequestParts;
    private boolean canComplete;

    /** Detail only. */
    private List<SparePartRequestResponseDto> sparePartRequests;
    /** Detail only. */
    private List<RelatedPurchaseOrderDto> purchaseOrders;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
