package com.famari.workshop.service.request;

import com.famari.workshop.enums.request.MaintenanceRequestStatus;

import java.util.EnumSet;
import java.util.Set;

/**
 * Status rules of the maintenance request workflow:
 * PENDING -> (assign technician) INSPECTING -> (diagnosis) IN_PROGRESS -> (complete) COMPLETED.
 * When an approved part is out of stock a purchase order is raised and the request waits in PARTS_REQUESTED;
 * receiving the order allocates the parts and moves it to APPROVED, from which work can be completed.
 */
public final class MaintenanceRequestWorkflow {

    private MaintenanceRequestWorkflow() {
    }

    /** Statuses counted as "In Progress" on the list (PHP scopeInProgress). */
    public static final Set<MaintenanceRequestStatus> IN_PROGRESS_GROUP = EnumSet.of(
            MaintenanceRequestStatus.INSPECTING, MaintenanceRequestStatus.PARTS_REQUESTED,
            MaintenanceRequestStatus.APPROVED, MaintenanceRequestStatus.IN_PROGRESS);

    /** A technician can be assigned (or replaced) before work starts. */
    public static final Set<MaintenanceRequestStatus> CAN_ASSIGN = EnumSet.of(
            MaintenanceRequestStatus.PENDING, MaintenanceRequestStatus.INSPECTING);

    /** The diagnosis can be entered once a technician is inspecting, and corrected while work is open. */
    public static final Set<MaintenanceRequestStatus> CAN_DIAGNOSE = IN_PROGRESS_GROUP;

    /** Parts can be requested while the request is being worked on. */
    public static final Set<MaintenanceRequestStatus> CAN_REQUEST_PARTS = IN_PROGRESS_GROUP;

    /** Work can be completed after the diagnosis, or once ordered parts arrived. */
    public static final Set<MaintenanceRequestStatus> CAN_COMPLETE = EnumSet.of(
            MaintenanceRequestStatus.IN_PROGRESS, MaintenanceRequestStatus.APPROVED);

    /** Closed requests: nothing can change any more. */
    public static final Set<MaintenanceRequestStatus> CLOSED = EnumSet.of(
            MaintenanceRequestStatus.COMPLETED, MaintenanceRequestStatus.CANCELLED);
}
