package com.famari.workshop.dto.request;

import com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A spare part requested for a maintenance request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SparePartRequestResponseDto {

    private Long id;
    private Long maintenanceRequestId;
    private Long sparePartId;
    private String sparePartName;
    private String partNumber;
    private BigDecimal unitCost;
    private Integer stockQuantity;
    private Integer quantityRequested;
    private Integer quantityApproved;
    private Integer quantityUsed;
    /** quantityRequested x unit cost (PHP getTotalCostAttribute). */
    private BigDecimal totalCost;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
    private MaintenanceSparePartRequestStatus status;
    private String justification;
    private LocalDateTime requestedDate;
    private LocalDateTime approvedDate;
    private Long approvedById;
    private String approvedByName;
    private String approvalNotes;
    /** True while the request waits for an approve/reject decision. */
    private boolean canDecide;
}
