package com.famari.fleet.controller.vehicle;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.fleet.dto.vehicle.VehicleCreateRequestDto;
import com.famari.fleet.dto.vehicle.VehicleRequestDto;
import com.famari.fleet.dto.vehicle.VehicleResponseDto;
import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.fleet.enums.vehicle.VehicleType;
import com.famari.fleet.service.vehicle.VehicleService;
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
 * Fleet vehicles (PHP FleetController: vehicles, storeVehicle, showVehicle, updateVehicle, destroyVehicle).
 */
@Tag(name = "Fleet - Vehicles")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/fleet/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    @Operation(summary = "Search vehicles (paged, newest first by default)")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping
    public PageResponse<VehicleResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) VehicleType type,
            @RequestParam(required = false) VehicleFuelType fuelType,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(vehicleService.search(search, status, type, fuelType,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Vehicles for dropdowns (optional status / type filter)")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) VehicleType type) {
        return ListResponse.success(vehicleService.lookup(status, type));
    }

    @Operation(summary = "One vehicle with its statistics")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping("/{id}")
    public Response<VehicleResponseDto> get(@PathVariable Long id) {
        return Response.success(vehicleService.getById(id));
    }

    @Operation(summary = "Create a vehicle, optionally with a trailer")
    @RequiredPermission(PermissionCode.FLEET_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<VehicleResponseDto> create(@Valid @RequestBody VehicleCreateRequestDto request) {
        String message = request.isRegisterTrailer()
                ? "Vehicle and trailer created successfully"
                : "Vehicle created successfully";
        return Response.success(vehicleService.create(request), message);
    }

    @Operation(summary = "Update a vehicle")
    @RequiredPermission(PermissionCode.FLEET_EDIT)
    @PutMapping("/{id}")
    public Response<VehicleResponseDto> update(@PathVariable Long id, @Valid @RequestBody VehicleRequestDto request) {
        return Response.success(vehicleService.update(id, request), "Vehicle updated successfully");
    }

    @Operation(summary = "Delete a vehicle (refused while it has trips or fuel records)")
    @RequiredPermission(PermissionCode.FLEET_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return Response.success("Vehicle deleted successfully");
    }
}
