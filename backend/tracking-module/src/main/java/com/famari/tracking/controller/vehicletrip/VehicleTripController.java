package com.famari.tracking.controller.vehicletrip;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.vehicletrip.VehicleTripDetailResponseDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripFilterDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripRequestDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripResponseDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripSummaryDto;
import com.famari.tracking.service.vehicletrip.VehicleTripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tracked vehicle trips (PHP /tracking/trips routes).
 */
@Tag(name = "Tracking - Trips")
@RestController
@RequiredArgsConstructor
@RequestMapping(TrackingConstants.BASE_PATH + "/trips")
public class VehicleTripController {

    private final VehicleTripService tripService;

    @Operation(summary = "Search trips by vehicle, driver, start date range and status (paged)")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping
    public PageResponse<VehicleTripResponseDto> list(
            @ParameterObject @ModelAttribute VehicleTripFilterDto filter,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(tripService.search(filter, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Totals of the trips matching the same filters (trips, distance, fuel, efficiency)")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/summary")
    public Response<VehicleTripSummaryDto> summary(@ParameterObject @ModelAttribute VehicleTripFilterDto filter) {
        return Response.success(tripService.summary(filter));
    }

    @Operation(summary = "Trip details with the GPS route recorded between its start and end")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/{id}")
    public Response<VehicleTripDetailResponseDto> get(@PathVariable Long id) {
        return Response.success(tripService.getDetail(id));
    }

    @Operation(summary = "Record a trip")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<VehicleTripResponseDto> create(@Valid @RequestBody VehicleTripRequestDto request) {
        return Response.success(tripService.create(request), "Trip created successfully.");
    }

    @Operation(summary = "Delete a trip")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        tripService.delete(id);
        return Response.success("Trip deleted successfully.");
    }
}
