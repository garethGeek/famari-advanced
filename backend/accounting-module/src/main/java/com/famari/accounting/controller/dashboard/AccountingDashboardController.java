package com.famari.accounting.controller.dashboard;

import com.famari.accounting.dto.dashboard.AccountingDashboardDto;
import com.famari.accounting.service.dashboard.AccountingDashboardService;
import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Accounting dashboard (PHP AccountingController@dashboard, route accounting.dashboard).
 */
@Tag(name = "Accounting - Dashboard")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/dashboard")
public class AccountingDashboardController {

    private final AccountingDashboardService dashboardService;

    @Operation(summary = "Financial summary, health indicators and recent activity")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public Response<AccountingDashboardDto> dashboard() {
        return Response.success(dashboardService.dashboard());
    }
}
