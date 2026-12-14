package com.famari.tracking.controller.report;

import com.famari.common.constants.PermissionCode;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.report.TrackingFuelReportDto;
import com.famari.tracking.dto.report.TrackingSummaryReportDto;
import com.famari.tracking.service.report.TrackingReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Tracking reports (PHP GET /tracking/reports?report_type=summary|fuel).
 */
@Tag(name = "Tracking - Reports")
@RestController
@RequiredArgsConstructor
@RequestMapping(TrackingConstants.BASE_PATH + "/reports")
public class TrackingReportController {

    private final TrackingReportService reportService;

    @Operation(summary = "Summary report: totals, per-vehicle summary, top performers, daily activity (default: last 30 days)")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/summary")
    public Response<TrackingSummaryReportDto> summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long vehicleId) {
        return Response.success(reportService.summary(startDate, endDate, vehicleId));
    }

    @Operation(summary = "Fuel analysis: sensor levels, alerts, consumption, cost estimates (default: last 30 days)")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/fuel")
    public Response<TrackingFuelReportDto> fuel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long vehicleId) {
        return Response.success(reportService.fuel(startDate, endDate, vehicleId));
    }
}
