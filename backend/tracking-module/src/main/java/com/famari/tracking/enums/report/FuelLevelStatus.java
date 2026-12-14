package com.famari.tracking.enums.report;

/**
 * Fuel level band of a sensor in the fuel report (PHP fuel report "Status" column).
 */
public enum FuelLevelStatus {
    /** The sensor has not reported a level yet. */
    NO_READING,
    /** Below 15 %. */
    CRITICAL,
    /** Below 25 %. */
    LOW,
    NORMAL,
    /** Above 90 %. */
    FULL
}
