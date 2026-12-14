package com.famari.tracking.controller.live;

import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.security.RequiredPermission;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.live.LivePositionDto;
import com.famari.tracking.service.live.LiveTrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Live vehicle positions (PHP GET /tracking/live-positions, VehicleTrackingController@getLivePositions,
 * and the vehicle list of @liveTracking).
 */
@Tag(name = "Tracking - Live")
@RestController
@RequiredArgsConstructor
@RequestMapping(TrackingConstants.BASE_PATH + "/live")
public class LiveTrackingController {

    private final LiveTrackingService liveTrackingService;

    @Operation(summary = "Latest position of each device / vehicle. onlineOnly=true (default) as PHP; "
            + "false also returns offline devices with their last known position")
    @RequiredPermission(PermissionCode.TRACKING_VIEW_REAL_TIME)
    @GetMapping
    public ListResponse<LivePositionDto> positions(
            @RequestParam(defaultValue = "true") boolean onlineOnly,
            @RequestParam(required = false) Long vehicleId) {
        return ListResponse.success(liveTrackingService.positions(onlineOnly, vehicleId));
    }
}
