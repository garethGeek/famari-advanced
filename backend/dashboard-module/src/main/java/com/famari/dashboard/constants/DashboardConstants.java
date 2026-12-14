package com.famari.dashboard.constants;

import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.trip.enums.trip.TripStatus;

import java.util.List;

/**
 * Windows, limits and status groups used by the dashboard (same values as the PHP DashboardController).
 */
public final class DashboardConstants {

    private DashboardConstants() {
    }

    /** Insurance / fitness / registration expiring within this many days counts as "maintenance due". */
    public static final int EXPIRY_ALERT_DAYS = 30;

    /** Upcoming maintenance list: schedules and next-service dates within this many days. */
    public static final int UPCOMING_MAINTENANCE_DAYS = 30;
    public static final int UPCOMING_MAINTENANCE_LIMIT = 10;

    /** Recent activity feed: records created within this many days, newest first. */
    public static final int RECENT_ACTIVITY_DAYS = 7;
    public static final int RECENT_ACTIVITY_LIMIT = 6;
    public static final int RECENT_TRIPS = 3;
    public static final int RECENT_EMPLOYEES = 2;
    public static final int RECENT_VEHICLES = 2;
    public static final int RECENT_CUSTOMERS = 2;
    public static final int RECENT_MAINTENANCE_REQUESTS = 1;

    /** Fleet activity table size. */
    public static final int VEHICLE_ACTIVITY_LIMIT = 10;

    /** A GPS device is "online" when it is active and talked to the server within this many minutes. */
    public static final int DEVICE_ONLINE_MINUTES = 30;

    /** PHP: whereIn('status', ['available', 'active', 'operational']). Only "available" exists in the schema. */
    public static final List<VehicleStatus> ACTIVE_VEHICLE_STATUSES = List.of(VehicleStatus.AVAILABLE);

    /** PHP: ['scheduled', 'in_progress', 'ongoing', 'active', 'started']. */
    public static final List<TripStatus> ACTIVE_TRIP_STATUSES = List.of(TripStatus.SCHEDULED, TripStatus.IN_PROGRESS);

    /** PHP: ['in_progress', 'ongoing', 'active', 'started'] (drivers currently on a trip). */
    public static final List<TripStatus> RUNNING_TRIP_STATUSES = List.of(TripStatus.IN_PROGRESS);

    /** PHP: ['completed', 'finished', 'done']. */
    public static final List<TripStatus> COMPLETED_TRIP_STATUSES = List.of(TripStatus.COMPLETED);
}
