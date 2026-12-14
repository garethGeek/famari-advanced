package com.famari.workshop.dto.jobcard;

import com.famari.workshop.enums.jobcard.JobCardPriority;
import com.famari.workshop.enums.jobcard.JobCardStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Job card for the list and the detail screen. The detail also carries the requisitions and the
 * action flags (which workflow buttons the screen may show); list rows leave those null.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCardResponseDto {

    private Long id;
    private String jobCardNumber;

    private Long vehicleId;
    /** "make model", as the PHP screens show it. */
    private String vehicleName;
    private String vehicleRegistrationNumber;

    private Long maintenanceRequestId;
    private String maintenanceRequestTitle;

    private Long createdByUserId;
    private String createdByUserName;

    private Long assignedToId;
    private String assignedToName;

    private String title;
    private String description;
    private JobCardPriority priority;
    private JobCardStatus status;
    private String diagnosis;
    private String workSummary;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
    private Integer estimatedHours;
    private Integer actualHours;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Integer currentMileage;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Detail only
    private List<JobCardRequisitionSummaryDto> requisitions;
    /** PHP hasActiveRequisitions: requisitions that are not completed or rejected. */
    private Boolean hasActiveRequisitions;
    private Boolean allRequisitionsApproved;
    private Boolean canEdit;
    private Boolean canStart;
    private Boolean canHold;
    private Boolean canComplete;
    private Boolean canDelete;
    private Boolean canAddRequisition;
}
