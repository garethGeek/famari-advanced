package com.famari.tracking.controller.fuelsensor;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.fuelsensor.FuelSensorRequestDto;
import com.famari.tracking.dto.fuelsensor.FuelSensorResponseDto;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import com.famari.tracking.service.fuelsensor.FuelSensorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

/**
 * Fuel level sensors (PHP /tracking/fuel-sensors routes).
 */
@Tag(name = "Tracking - Fuel sensors")
@RestController
@RequiredArgsConstructor
@RequestMapping(TrackingConstants.BASE_PATH + "/fuel-sensors")
public class FuelSensorController {

    private final FuelSensorService fuelSensorService;

    @Operation(summary = "Search fuel sensors (paged, newest first)")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping
    public PageResponse<FuelSensorResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) FuelSensorStatus status,
            @RequestParam(required = false) String sensorType,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(fuelSensorService.search(search, vehicleId, status, sensorType,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One fuel sensor")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/{id}")
    public Response<FuelSensorResponseDto> get(@PathVariable Long id) {
        return Response.success(fuelSensorService.getById(id));
    }

    @Operation(summary = "Add a fuel sensor")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<FuelSensorResponseDto> create(@Valid @RequestBody FuelSensorRequestDto request) {
        return Response.success(fuelSensorService.create(request), "Fuel sensor added successfully.");
    }

    @Operation(summary = "Update a fuel sensor")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @PutMapping("/{id}")
    public Response<FuelSensorResponseDto> update(@PathVariable Long id, @Valid @RequestBody FuelSensorRequestDto request) {
        return Response.success(fuelSensorService.update(id, request), "Fuel sensor updated successfully.");
    }

    @Operation(summary = "Delete a fuel sensor")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        fuelSensorService.delete(id);
        return Response.success("Fuel sensor deleted successfully.");
    }
}
