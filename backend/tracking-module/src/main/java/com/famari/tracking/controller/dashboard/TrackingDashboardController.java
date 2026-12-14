package com.famari.tracking.controller.dashboard;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.dashboard.TrackingDashboardResponseDto;
import com.famari.tracking.dto.dashboard.VehicleTrackingStatusDto;
import com.famari.tracking.service.dashboard.TrackingDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tracking dashboard (PHP GET /tracking, VehicleTrackingController@index).
 */
@Tag(name = "Tracking - Dashboard")
@RestController
@RequiredArgsConstructor
@RequestMapping(TrackingConstants.BASE_PATH + "/dashboard")
public class TrackingDashboardController {

    private final TrackingDashboardService dashboardService;

    @Operation(summary = "Stat cards (vehicles, tracked, online devices, ongoing trips) and online devices")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping
    public Response<TrackingDashboardResponseDto> dashboard() {
        return Response.success(dashboardService.getDashboard());
    }

    @Operation(summary = "Vehicle status table: each vehicle with its device, online state and fuel level (paged)")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/vehicles")
    public PageResponse<VehicleTrackingStatusDto> vehicles(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "registrationNumber") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(dashboardService.vehicleStatuses(search, PageUtil.of(page, size, sortBy, direction)));
    }
}
