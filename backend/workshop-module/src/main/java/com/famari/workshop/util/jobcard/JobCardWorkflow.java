package com.famari.workshop.util.jobcard;

import com.famari.workshop.enums.jobcard.JobCardStatus;
import com.famari.workshop.enums.requisition.RequisitionListStatus;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/**
 * Status rules of a job card (PHP JobCard model + JobCardController checks), shared by the
 * service (to enforce them) and the mapper (to tell the screen which actions are available).
 */
public final class JobCardWorkflow {

    private JobCardWorkflow() {
    }

    /** PHP edit/update: only created or on-hold job cards can be edited. */
    public static final Set<JobCardStatus> EDITABLE = EnumSet.of(JobCardStatus.CREATED, JobCardStatus.ON_HOLD);

    /** Start (mark in progress) is allowed from created, and from on hold to resume the work. */
    public static final Set<JobCardStatus> STARTABLE = EnumSet.of(JobCardStatus.CREATED, JobCardStatus.ON_HOLD);

    /** PHP show view: the "On Hold" button appears for created and in-progress job cards. */
    public static final Set<JobCardStatus> HOLDABLE = EnumSet.of(JobCardStatus.CREATED, JobCardStatus.IN_PROGRESS);

    /** PHP: no requisitions for completed or cancelled job cards. */
    public static final Set<JobCardStatus> CLOSED = EnumSet.of(JobCardStatus.COMPLETED, JobCardStatus.CANCELLED);

    /**
     * Requisition statuses that stop a job card from starting. PHP required every requisition to be
     * "approved"; completed requisitions (already past approval) and rejected ones (closed, cannot be
     * edited or deleted) no longer block, otherwise a single rejection would lock the job card forever.
     */
    public static final Set<RequisitionListStatus> BLOCKING_REQUISITION = EnumSet.of(
            RequisitionListStatus.DRAFT,
            RequisitionListStatus.SUBMITTED,
            RequisitionListStatus.MANAGER_PENDING,
            RequisitionListStatus.HEAD_PENDING);

    /** PHP getPendingRequisitions(): everything except completed and rejected. */
    public static final Set<RequisitionListStatus> ACTIVE_REQUISITION = EnumSet.of(
            RequisitionListStatus.DRAFT,
            RequisitionListStatus.SUBMITTED,
            RequisitionListStatus.MANAGER_PENDING,
            RequisitionListStatus.HEAD_PENDING,
            RequisitionListStatus.APPROVED);

    public static boolean isEditable(JobCardStatus status) {
        return EDITABLE.contains(status);
    }

    public static boolean isHoldable(JobCardStatus status) {
        return HOLDABLE.contains(status);
    }

    public static boolean isCompletable(JobCardStatus status) {
        return status == JobCardStatus.IN_PROGRESS;
    }

    public static boolean acceptsRequisitions(JobCardStatus status) {
        return !CLOSED.contains(status);
    }

    /** PHP allRequisitionsApproved(), with completed/rejected requisitions not blocking (see above). */
    public static boolean allRequisitionsApproved(Collection<RequisitionListStatus> requisitionStatuses) {
        return requisitionStatuses.stream().noneMatch(BLOCKING_REQUISITION::contains);
    }

    public static boolean isStartable(JobCardStatus status, Collection<RequisitionListStatus> requisitionStatuses) {
        return STARTABLE.contains(status) && allRequisitionsApproved(requisitionStatuses);
    }

    /** PHP destroy: only a created job card without requisitions can be deleted. */
    public static boolean isDeletable(JobCardStatus status, long requisitionCount) {
        return status == JobCardStatus.CREATED && requisitionCount == 0;
    }
}
