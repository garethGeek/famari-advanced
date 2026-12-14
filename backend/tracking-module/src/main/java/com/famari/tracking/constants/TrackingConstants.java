package com.famari.tracking.constants;

import com.famari.common.constants.AppConstants;

/**
 * Constants of the GPS tracking module.
 */
public final class TrackingConstants {

    private TrackingConstants() {
    }

    public static final String BASE_PATH = AppConstants.API_V1 + "/tracking";

    /** Public endpoint GPS devices post to (listed in app.security.public-paths). */
    public static final String GPS_DATA_PATH = BASE_PATH + "/gps-data";

    /** tracking_devices.device_type values (PHP validation: teltonika, sino_track, other). */
    public static final String DEVICE_TYPE_PATTERN = "^(teltonika|sino_track|other)$";
    public static final String DEVICE_TYPE_MESSAGE = "Device type must be one of: teltonika, sino_track, other";

    /** fuel_sensors.sensor_type values (PHP validation: analog, digital, can_bus). */
    public static final String SENSOR_TYPE_PATTERN = "^(analog|digital|can_bus)$";
    public static final String SENSOR_TYPE_MESSAGE = "Sensor type must be one of: analog, digital, can_bus";

    /** Fuel level alerts of the fuel report (percent of tank capacity). */
    public static final double LOW_FUEL_PERCENT = 25;
    public static final double CRITICAL_FUEL_PERCENT = 15;
    public static final double FULL_FUEL_PERCENT = 90;

    /** Largest value the vehicle_trips.fuel_efficiency column (5,2) can hold. */
    public static final String MAX_FUEL_EFFICIENCY = "999.99";

    public static final String AUDIT_DEVICE = "TrackingDevice";
    public static final String AUDIT_FUEL_SENSOR = "FuelSensor";
    public static final String AUDIT_VEHICLE_TRIP = "VehicleTrip";
}
