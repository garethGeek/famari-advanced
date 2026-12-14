package com.famari.workshop.enums.request;

/**
 * Values of maintenance_requests.status (PHP values: pending, inspecting, parts_requested, approved, in_progress, completed, cancelled).
 */
public enum MaintenanceRequestStatus {
    PENDING,
    INSPECTING,
    PARTS_REQUESTED,
    APPROVED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
