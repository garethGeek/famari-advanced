package com.famari.tracking.controller.gps;

import com.famari.tracking.constants.TrackingConstants;
import com.famari.common.response.Response;
import com.famari.tracking.dto.gps.GpsDataRequestDto;
import com.famari.tracking.dto.gps.GpsReceiptDto;
import com.famari.tracking.service.gps.GpsDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * GPS messages from tracking devices (PHP POST /tracking/api/gps-data, VehicleTrackingController@receiveGpsData).
 * PUBLIC: devices post without a user token (app.security.public-paths). No permission applies.
 */
@Tag(name = "Tracking - GPS data (devices)")
@RestController
@RequiredArgsConstructor
public class GpsDataController {

    private final GpsDataService gpsDataService;

    @Operation(summary = "Receive a GPS message from a device (public, no token). The device is identified by "
            + "deviceId / device_id and must exist and be active")
    @SecurityRequirements
    @PostMapping(value = TrackingConstants.GPS_DATA_PATH, consumes = MediaType.APPLICATION_JSON_VALUE)
    public Response<GpsReceiptDto> receive(@Valid @RequestBody GpsDataRequestDto request) {
        return Response.success(gpsDataService.receive(request), "GPS data received successfully");
    }
}
