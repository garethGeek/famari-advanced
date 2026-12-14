package com.famari.trip.controller.trip;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.trip.dto.trip.TripCreateRequestDto;
import com.famari.trip.dto.trip.TripResponseDto;
import com.famari.trip.dto.trip.TripSaveResultDto;
import com.famari.trip.dto.trip.TripStatsResponseDto;
import com.famari.trip.dto.trip.TripUpdateRequestDto;
import com.famari.trip.enums.trip.TripStatus;
import com.famari.trip.service.trip.TripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Trips (PHP TripController, routes trips.*).
 */
@Tag(name = "Trips")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/trips")
public class TripController {

    private final TripService tripService;

    @Operation(summary = "Search trips (paged, newest first by default); from/to filter the departure date")
    @RequiredPermission(PermissionCode.TRIPS_VIEW)
    @GetMapping
    public PageResponse<TripResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TripStatus status,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long driverId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(tripService.search(search, status, vehicleId, driverId, customerId, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Trips in progress (tracking)")
    @RequiredPermission(PermissionCode.TRIPS_VIEW)
    @GetMapping("/active")
    public ListResponse<TripResponseDto> active() {
        return ListResponse.success(tripService.active());
    }

    @Operation(summary = "Trip counts per status and totals; pass customerId for one customer")
    @RequiredPermission(PermissionCode.TRIPS_VIEW)
    @GetMapping("/stats")
    public Response<TripStatsResponseDto> stats(@RequestParam(required = false) Long customerId) {
        return Response.success(tripService.stats(customerId));
    }

    @Operation(summary = "One trip")
    @RequiredPermission(PermissionCode.TRIPS_VIEW)
    @GetMapping("/{id}")
    public Response<TripResponseDto> get(@PathVariable Long id) {
        return Response.success(tripService.getById(id));
    }

    @Operation(summary = "Create a trip (SMS to the driver and the customer)")
    @RequiredPermission(PermissionCode.TRIPS_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<TripResponseDto> create(@Valid @RequestBody TripCreateRequestDto request) {
        TripSaveResultDto result = tripService.create(request);
        return Response.success(result.getTrip(), result.getMessage());
    }

    @Operation(summary = "Update a trip (SMS to the driver and the customer when the status changes)")
    @RequiredPermission(PermissionCode.TRIPS_EDIT)
    @PutMapping("/{id}")
    public Response<TripResponseDto> update(@PathVariable Long id, @Valid @RequestBody TripUpdateRequestDto request) {
        TripSaveResultDto result = tripService.update(id, request);
        return Response.success(result.getTrip(), result.getMessage());
    }

    @Operation(summary = "Delete a trip")
    @RequiredPermission(PermissionCode.TRIPS_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        tripService.delete(id);
        return Response.success("Trip deleted successfully.");
    }
}
