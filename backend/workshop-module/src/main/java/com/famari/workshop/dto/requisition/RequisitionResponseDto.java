package com.famari.workshop.dto.requisition;

import com.famari.workshop.enums.jobcard.JobCardStatus;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Requisition list for the list, the approval queues and the detail screen.
 * List rows carry itemCount only; queues and the detail also carry the items.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitionResponseDto {

    private Long id;
    private String requisitionNumber;

    private Long jobCardId;
    private String jobCardNumber;
    private String jobCardTitle;
    private JobCardStatus jobCardStatus;

    private Long vehicleId;
    /** "make model", as the PHP screens show it. */
    private String vehicleName;
    private String vehicleRegistrationNumber;

    private Long createdByUserId;
    private String createdByUserName;
    private Long managerApprovedById;
    private String managerApprovedByName;
    private Long headApprovedById;
    private String headApprovedByName;

    private RequisitionListStatus status;
    private BigDecimal totalAmount;
    private String description;
    private String reason;
    private String managerRemarks;
    private String headRemarks;
    private LocalDateTime submittedAt;
    private LocalDateTime managerApprovedAt;
    private LocalDateTime managerRejectedAt;
    private LocalDateTime headApprovedAt;
    private LocalDateTime headRejectedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private long itemCount;
    private List<RequisitionItemResponseDto> items;
    private RequisitionApprovalProgressDto approvalProgress;

    // Which workflow actions are allowed in the current status
    private boolean canEdit;
    private boolean canDelete;
    private boolean canSubmit;
    private boolean canManagerDecide;
    private boolean canHeadDecide;
    private boolean canComplete;
}
