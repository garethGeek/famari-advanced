package com.famari.workshop.dto.purchaseorder;

import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Purchase order. items is filled by the detail endpoint only; the can* flags say which actions the
 * status allows.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderResponseDto {

    private Long id;
    private String poNumber;
    private PurchaseOrderStatus status;
    private BigDecimal totalAmount;
    private String supplierName;
    private String supplierContact;
    private String notes;

    /** Employee who raised it; "System" when generated without an employee record (as in PHP). */
    private Long createdById;
    private String createdByName;

    private Long maintenanceRequestId;
    private String maintenanceRequestTitle;
    private String maintenanceRequestDescription;
    private String vehicleRegistrationNumber;
    private String vehicleMake;
    private String vehicleModel;

    private String approvedBy;
    private LocalDateTime approvedAt;
    private LocalDateTime orderedAt;
    private LocalDateTime receivedAt;

    private boolean canApprove;
    private boolean canCancel;
    private boolean canMarkOrdered;
    private boolean canReceive;

    /** Detail only. */
    private List<PurchaseOrderItemResponseDto> items;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
