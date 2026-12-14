package com.famari.common.constants;

/**
 * System-wide constants.
 */
public final class AppConstants {

    private AppConstants() {
    }

    /** Prefix of every REST endpoint. */
    public static final String API_V1 = "/api/v1";

    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final String DEFAULT_PAGE_SIZE = "20";
    public static final int MAX_PAGE_SIZE = 500;
    public static final String DEFAULT_SORT_BY = "id";
    public static final String DEFAULT_SORT_DIRECTION = "desc";

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIME_FORMAT = "HH:mm:ss";

    /** Auditor name used when no user is logged in (seeders, schedulers, device callbacks). */
    public static final String SYSTEM_USER = "SYSTEM";

    public static final String DEFAULT_CURRENCY = "TZS";
    public static final String COMPANY_NAME = "Famari Investment Company";
}
