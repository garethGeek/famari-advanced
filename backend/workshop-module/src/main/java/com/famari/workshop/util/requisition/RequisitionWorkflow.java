package com.famari.workshop.util.requisition;

import com.famari.workshop.entity.requisition.RequisitionList;
import com.famari.workshop.entity.requisition.RequisitionListItem;
import com.famari.workshop.enums.requisition.RequisitionListItemStatus;
import com.famari.workshop.enums.requisition.RequisitionListStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Status rules of a requisition list (PHP RequisitionList model: canSubmit, canApproveByManager,
 * canApproveByHead, and the controller checks).
 * Workflow: DRAFT -> MANAGER_PENDING -> HEAD_PENDING -> APPROVED -> COMPLETED,
 * with MANAGER_REJECTED / HEAD_REJECTED as end states.
 */
public final class RequisitionWorkflow {

    private RequisitionWorkflow() {
    }

    /** Item types accepted by the PHP validation (items.*.item_type). */
    public static final List<String> ITEM_TYPES = List.of("spare_part", "material", "supply", "other");

    /** Regex used by the request DTO for item_type. */
    public static final String ITEM_TYPE_PATTERN = "spare_part|material|supply|other";

    public static final String DEFAULT_UNIT = "pcs";

    public static final String DEFAULT_REJECT_REMARKS = "No remarks provided";

    public static final Set<RequisitionListStatus> REJECTED =
            Set.of(RequisitionListStatus.MANAGER_REJECTED, RequisitionListStatus.HEAD_REJECTED);

    public static boolean isEditable(RequisitionListStatus status) {
        return status == RequisitionListStatus.DRAFT;
    }

    public static boolean isDeletable(RequisitionListStatus status) {
        return status == RequisitionListStatus.DRAFT;
    }

    public static boolean canSubmit(RequisitionListStatus status, long itemCount) {
        return status == RequisitionListStatus.DRAFT && itemCount > 0;
    }

    public static boolean canManagerDecide(RequisitionListStatus status) {
        return status == RequisitionListStatus.MANAGER_PENDING;
    }

    public static boolean canHeadDecide(RequisitionListStatus status) {
        return status == RequisitionListStatus.HEAD_PENDING;
    }

    public static boolean canComplete(RequisitionListStatus status) {
        return status == RequisitionListStatus.APPROVED;
    }

    /** True for requisitions that closing a job card should complete (not yet completed, not rejected). */
    public static boolean isOpen(RequisitionListStatus status) {
        return status != RequisitionListStatus.COMPLETED && !REJECTED.contains(status);
    }

    /**
     * Marks a requisition completed (PHP markAsCompleted) and its approved items fulfilled.
     */
    public static void complete(RequisitionList requisition, LocalDateTime when) {
        requisition.setStatus(RequisitionListStatus.COMPLETED);
        requisition.setCompletedAt(when);
        setItemStatus(requisition, RequisitionListItemStatus.APPROVED, RequisitionListItemStatus.FULFILLED);
    }

    /** Moves every item in status {@code from} (any status when null) to {@code to}. */
    public static void setItemStatus(RequisitionList requisition, RequisitionListItemStatus from, RequisitionListItemStatus to) {
        for (RequisitionListItem item : requisition.getItems()) {
            if (from == null || item.getStatus() == from) {
                item.setStatus(to);
            }
        }
    }
}
