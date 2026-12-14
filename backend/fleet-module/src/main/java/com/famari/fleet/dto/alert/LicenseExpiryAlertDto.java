package com.famari.fleet.dto.alert;

import com.famari.fleet.dto.driver.DriverResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Driver licence expiry alert (PHP view fleet/alerts/license_expiry, shown on the drivers page).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LicenseExpiryAlertDto {

    /** Look-ahead window in days. */
    private int days;
    /** Licences expiring within the window, already expired included (PHP $expiringSoon). */
    private long expiringSoon;
    /** Of those, licences that have already expired. */
    private long expired;
    /** The drivers concerned, soonest expiry first. */
    private List<DriverResponseDto> drivers;
}
