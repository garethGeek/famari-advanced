package com.famari.dashboard.enums.dashboard;

/**
 * Status shown in the dashboard "Fleet Activity" table (PHP getVehicleActivities).
 * {@code priority} orders the table: vehicles on a trip first, out-of-service last.
 */
public enum VehicleActivityStatus {
    ON_TRIP(4),
    MAINTENANCE(3),
    MAINTENANCE_DUE(3),
    AVAILABLE(2),
    IN_USE(2),
    OUT_OF_SERVICE(1);

    private final int priority;

    VehicleActivityStatus(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }
}
