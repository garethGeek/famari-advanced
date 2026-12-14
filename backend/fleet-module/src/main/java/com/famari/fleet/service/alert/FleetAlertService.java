package com.famari.fleet.service.alert;

import com.famari.fleet.dto.alert.LicenseExpiryAlertDto;

/**
 * Fleet alerts (PHP view fleet/alerts/license_expiry).
 */
public interface FleetAlertService {

    /** Drivers whose licence expires within the next days (already expired included). */
    LicenseExpiryAlertDto licenseExpiry(int days);
}
