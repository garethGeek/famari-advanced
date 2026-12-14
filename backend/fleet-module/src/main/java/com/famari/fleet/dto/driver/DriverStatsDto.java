package com.famari.fleet.dto.driver;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summary cards of the PHP drivers index page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverStatsDto {

    private long totalDrivers;
    private long activeDrivers;
    /** Staff drivers (linked to an employee). */
    private long employeeDrivers;
    private long externalDrivers;
    /** Licence expiry within the next 30 days, already expired included (PHP rule). */
    private long expiringSoon;
}
