package com.famari.tracking.controller.gps;

import com.famari.common.constants.PermissionCode;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.gps.GpsHistoryResponseDto;
import com.famari.tracking.service.gps.GpsDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * GPS history for signed-in users (kept off /gps-data, which is public for devices).
 */
@Tag(name = "Tracking - GPS history")
@RestController
@RequiredArgsConstructor
@RequestMapping(TrackingConstants.BASE_PATH + "/history")
public class GpsHistoryController {

    private final GpsDataService gpsDataService;

    @Operation(summary = "GPS points of a vehicle or device between two times (oldest first). Defaults to the last "
            + "24 hours; the range is limited (app.tracking.max-history-days) and so is the number of points")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping
    public Response<GpsHistoryResponseDto> history(
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long trackingDeviceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "true") boolean validOnly,
            @RequestParam(required = false) Integer limit) {
        return Response.success(gpsDataService.history(vehicleId, trackingDeviceId, from, to, validOnly, limit));
    }
}
