package com.famari.fleet.controller.driver;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.fleet.dto.driver.DriverCreateRequestDto;
import com.famari.fleet.dto.driver.DriverEmployeeDto;
import com.famari.fleet.dto.driver.DriverResponseDto;
import com.famari.fleet.dto.driver.DriverStatsDto;
import com.famari.fleet.dto.driver.DriverUpdateRequestDto;
import com.famari.fleet.enums.driver.DriverStatus;
import com.famari.fleet.enums.driver.DriverType;
import com.famari.fleet.service.driver.DriverService;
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
 * Fleet drivers (PHP FleetController: drivers, createDriver, storeDriver, showDriver, updateDriver,
 * destroyDriver, getEmployeeDetails).
 */
@Tag(name = "Fleet - Drivers")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/fleet/drivers")
public class DriverController {

    private final DriverService driverService;

    @Operation(summary = "Search drivers (paged, newest first by default)")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping
    public PageResponse<DriverResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) DriverStatus status,
            @RequestParam(required = false) DriverType type,
            @RequestParam(required = false) Boolean expiring,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(driverService.search(search, status, type, expiring,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Driver summary cards (total, active, staff, external, licences expiring soon)")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping("/stats")
    public Response<DriverStatsDto> stats() {
        return Response.success(driverService.stats());
    }

    @Operation(summary = "Drivers for dropdowns (optional status filter)")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(@RequestParam(required = false) DriverStatus status) {
        return ListResponse.success(driverService.lookup(status));
    }

    @Operation(summary = "Active employees that can be registered as drivers")
    @RequiredPermission(PermissionCode.FLEET_CREATE)
    @GetMapping("/available-employees")
    public ListResponse<DriverEmployeeDto> availableEmployees() {
        return ListResponse.success(driverService.availableEmployees());
    }

    @Operation(summary = "Employee details for driver registration")
    @RequiredPermission(PermissionCode.FLEET_CREATE)
    @GetMapping("/employees/{employeeId}")
    public Response<DriverEmployeeDto> employeeDetails(@PathVariable Long employeeId) {
        return Response.success(driverService.employeeDetails(employeeId));
    }

    @Operation(summary = "One driver with employee details and trip history")
    @RequiredPermission(PermissionCode.FLEET_VIEW)
    @GetMapping("/{id}")
    public Response<DriverResponseDto> get(@PathVariable Long id) {
        return Response.success(driverService.getById(id));
    }

    @Operation(summary = "Create a staff (employeeId) or external driver")
    @RequiredPermission(PermissionCode.FLEET_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<DriverResponseDto> create(@Valid @RequestBody DriverCreateRequestDto request) {
        DriverResponseDto driver = driverService.create(request);
        String kind = driver.getDriverType() == DriverType.EMPLOYEE ? "Employee" : "External";
        return Response.success(driver, kind + " driver created successfully: " + driver.getFullName());
    }

    @Operation(summary = "Update a driver")
    @RequiredPermission(PermissionCode.FLEET_EDIT)
    @PutMapping("/{id}")
    public Response<DriverResponseDto> update(@PathVariable Long id, @Valid @RequestBody DriverUpdateRequestDto request) {
        return Response.success(driverService.update(id, request), "Driver updated successfully");
    }

    @Operation(summary = "Delete a driver (refused while they have trips)")
    @RequiredPermission(PermissionCode.FLEET_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        driverService.delete(id);
        return Response.success("Driver deleted successfully");
    }
}
