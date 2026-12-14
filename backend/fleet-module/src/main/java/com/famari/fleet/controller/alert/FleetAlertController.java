package com.famari.fleet.controller.alert;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.fleet.constants.FleetConstants;
import com.famari.fleet.dto.alert.LicenseExpiryAlertDto;
import com.famari.fleet.service.alert.FleetAlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Fleet alerts (PHP partial fleet/alerts/license_expiry included on the drivers page).
 */
@Tag(name = "Fleet - Alerts")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/fleet/alerts")
public class FleetAlertController {

    private final FleetAlertService fleetAlertService;

    @Operation(summary = "Driver licences expiring within the next days (expired included)")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping("/license-expiry")
    public Response<LicenseExpiryAlertDto> licenseExpiry(
            @RequestParam(defaultValue = "" + FleetConstants.LICENSE_EXPIRY_ALERT_DAYS)
            @Min(value = 0, message = "Days may not be negative")
            @Max(value = 365, message = "Days may not be more than 365") int days) {
        return Response.success(fleetAlertService.licenseExpiry(days));
    }
}
