package com.famari.dashboard.controller.dashboard;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.dashboard.dto.dashboard.DashboardSummaryResponseDto;
import com.famari.dashboard.dto.dashboard.RecentActivityResponseDto;
import com.famari.dashboard.dto.dashboard.UpcomingMaintenanceResponseDto;
import com.famari.dashboard.dto.dashboard.VehicleActivityResponseDto;
import com.famari.dashboard.service.dashboard.DashboardActivityService;
import com.famari.dashboard.service.dashboard.DashboardSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Main dashboard (PHP DashboardController@index, route /dashboard). The page loads the four parts in parallel.
 */
@Tag(name = "Dashboard")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/dashboard")
public class DashboardController {

    private final DashboardSummaryService summaryService;
    private final DashboardActivityService activityService;

    @Operation(summary = "Dashboard KPIs: fleet, trips, finance, maintenance, fuel, HR, customers, inventory, banking, GPS")
    @RequiredPermission(PermissionCode.DASHBOARD_VIEW)
    @GetMapping
    public Response<DashboardSummaryResponseDto> summary() {
        return Response.success(summaryService.getSummary());
    }

    @Operation(summary = "Fleet activity table: first 10 vehicles with driver, status and last trip")
    @RequiredPermission(PermissionCode.DASHBOARD_VIEW)
    @GetMapping("/vehicle-activities")
    public ListResponse<VehicleActivityResponseDto> vehicleActivities() {
        return ListResponse.success(activityService.getVehicleActivities());
    }

    @Operation(summary = "Recent activities feed: records created in the last 7 days")
    @RequiredPermission(PermissionCode.DASHBOARD_VIEW)
    @GetMapping("/recent-activities")
    public ListResponse<RecentActivityResponseDto> recentActivities() {
        return ListResponse.success(activityService.getRecentActivities());
    }

    @Operation(summary = "Maintenance schedules and next-service dates due in the next 30 days")
    @RequiredPermission(PermissionCode.DASHBOARD_VIEW)
    @GetMapping("/upcoming-maintenance")
    public ListResponse<UpcomingMaintenanceResponseDto> upcomingMaintenance() {
        return ListResponse.success(activityService.getUpcomingMaintenance());
    }
}
