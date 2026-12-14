package com.famari.fuel.controller.station;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.fuel.dto.station.FuelStationRequestDto;
import com.famari.fuel.dto.station.FuelStationResponseDto;
import com.famari.fuel.dto.station.FuelStationSummaryDto;
import com.famari.fuel.service.station.FuelStationService;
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
 * Fuel stations (PHP FuelController: stations, storeStation, showStation, updateStation, destroyStation).
 */
@Tag(name = "Fuel - Stations")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/fuel/stations")
public class FuelStationController {

    private final FuelStationService fuelStationService;

    @Operation(summary = "Search fuel stations (paged, by name). active=true gives the PHP list (active only)")
    @RequiredPermission(PermissionCode.FUEL_VIEW)
    @GetMapping
    public PageResponse<FuelStationResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(fuelStationService.search(search, active, brand, city,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Summary cards over active stations: count, average diesel/petrol price, brands")
    @RequiredPermission(PermissionCode.FUEL_VIEW)
    @GetMapping("/summary")
    public Response<FuelStationSummaryDto> summary() {
        return Response.success(fuelStationService.summary());
    }

    @Operation(summary = "Active fuel stations for dropdowns")
    @RequiredPermission(PermissionCode.FUEL_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup() {
        return ListResponse.success(fuelStationService.lookup());
    }

    @Operation(summary = "One fuel station")
    @RequiredPermission(PermissionCode.FUEL_VIEW)
    @GetMapping("/{id}")
    public Response<FuelStationResponseDto> get(@PathVariable Long id) {
        return Response.success(fuelStationService.getById(id));
    }

    @Operation(summary = "Create a fuel station")
    @RequiredPermission(PermissionCode.FUEL_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<FuelStationResponseDto> create(@Valid @RequestBody FuelStationRequestDto request) {
        return Response.success(fuelStationService.create(request), "Fuel station created successfully");
    }

    @Operation(summary = "Update a fuel station")
    @RequiredPermission(PermissionCode.FUEL_EDIT)
    @PutMapping("/{id}")
    public Response<FuelStationResponseDto> update(@PathVariable Long id,
                                                   @Valid @RequestBody FuelStationRequestDto request) {
        return Response.success(fuelStationService.update(id, request), "Fuel station updated successfully");
    }

    @Operation(summary = "Delete a fuel station")
    @RequiredPermission(PermissionCode.FUEL_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        fuelStationService.delete(id);
        return Response.success("Fuel station deleted successfully");
    }
}
