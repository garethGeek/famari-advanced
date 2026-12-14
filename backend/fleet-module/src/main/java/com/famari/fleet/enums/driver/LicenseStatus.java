package com.famari.fleet.enums.driver;

/**
 * Licence state shown next to the expiry date (PHP drivers/index and drivers/show):
 * EXPIRED when the expiry date is today or earlier, EXPIRING_SOON within 30 days, VALID otherwise. Not stored.
 */
public enum LicenseStatus {
    VALID,
    EXPIRING_SOON,
    EXPIRED
}
