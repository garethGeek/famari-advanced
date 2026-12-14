package com.famari.tracking.controller.device;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.device.TrackingDeviceRequestDto;
import com.famari.tracking.dto.device.TrackingDeviceResponseDto;
import com.famari.tracking.enums.device.TrackingDeviceStatus;
import com.famari.tracking.service.device.TrackingDeviceService;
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
 * GPS tracking devices (PHP /tracking/devices routes).
 */
@Tag(name = "Tracking - Devices")
@RestController
@RequiredArgsConstructor
@RequestMapping(TrackingConstants.BASE_PATH + "/devices")
public class TrackingDeviceController {

    private final TrackingDeviceService deviceService;

    @Operation(summary = "Search tracking devices (paged)")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping
    public PageResponse<TrackingDeviceResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TrackingDeviceStatus status,
            @RequestParam(required = false) String deviceType,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String direction) {
        return PageResponse.success(deviceService.search(search, status, deviceType, vehicleId,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Tracking devices for dropdowns {id, name: 'IMEI - REG', code: IMEI}")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(
            @RequestParam(required = false) TrackingDeviceStatus status,
            @RequestParam(required = false) Long vehicleId) {
        return ListResponse.success(deviceService.lookup(status, vehicleId));
    }

    @Operation(summary = "Vehicles without a tracking device {id, name: 'Make Model (Year)', code: registration}")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/unassigned-vehicles")
    public ListResponse<LookupDto> unassignedVehicles() {
        return ListResponse.success(deviceService.unassignedVehicles());
    }

    @Operation(summary = "One tracking device")
    @RequiredPermission(PermissionCode.TRACKING_VIEW)
    @GetMapping("/{id}")
    public Response<TrackingDeviceResponseDto> get(@PathVariable Long id) {
        return Response.success(deviceService.getById(id));
    }

    @Operation(summary = "Add a tracking device")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<TrackingDeviceResponseDto> create(@Valid @RequestBody TrackingDeviceRequestDto request) {
        return Response.success(deviceService.create(request), "Tracking device added successfully.");
    }

    @Operation(summary = "Update a tracking device")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @PutMapping("/{id}")
    public Response<TrackingDeviceResponseDto> update(@PathVariable Long id, @Valid @RequestBody TrackingDeviceRequestDto request) {
        return Response.success(deviceService.update(id, request), "Tracking device updated successfully.");
    }

    @Operation(summary = "Delete a tracking device with its GPS history and fuel sensors (its trips are kept)")
    @RequiredPermission(PermissionCode.TRACKING_MANAGE_DEVICES)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return Response.success("Tracking device deleted successfully.");
    }
}
