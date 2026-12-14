package com.famari.fleet.constants;

import java.util.Set;

/**
 * Fleet module constants (values taken from the PHP FleetController and views).
 */
public final class FleetConstants {

    private FleetConstants() {
    }

    /** A driver licence expiring within this many days is "expiring soon" (PHP: now()->addDays(30)). */
    public static final int LICENSE_EXPIRY_ALERT_DAYS = 30;

    /** Oldest accepted vehicle year (PHP rule min:1900); the newest is next year. */
    public static final int MIN_VEHICLE_YEAR = 1900;

    /** Number of recent trips shown on the driver detail page (PHP: $driver->trips->take(5)). */
    public static final int DRIVER_RECENT_TRIPS = 5;

    public static final Set<String> VEHICLE_SORT_FIELDS = Set.of(
            "id", "createdAt", "updatedAt", "registrationNumber", "chassisNumber", "make", "model", "year",
            "type", "fuelType", "status", "currentMileage", "capacity");

    public static final Set<String> DRIVER_SORT_FIELDS = Set.of(
            "id", "createdAt", "updatedAt", "firstName", "lastName", "licenseNumber", "licenseExpiry",
            "status", "email", "phone");
}
