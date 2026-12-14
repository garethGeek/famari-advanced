package com.famari.workshop.controller.maintenance;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.workshop.dto.maintenance.MaintenanceRecordRequestDto;
import com.famari.workshop.dto.maintenance.MaintenanceRecordResponseDto;
import com.famari.workshop.dto.maintenance.MaintenanceRecordStatsDto;
import com.famari.workshop.service.maintenance.MaintenanceRecordService;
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
 * Maintenance records (PHP WorkshopController: maintenance, storeMaintenance, showMaintenance,
 * updateMaintenance, destroyMaintenance; routes workshop.maintenance.*).
 */
@Tag(name = "Workshop - Maintenance Records")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/maintenance-records")
public class MaintenanceRecordController {

    private final MaintenanceRecordService recordService;

    @Operation(summary = "Search maintenance records (paged, newest service first)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping
    public PageResponse<MaintenanceRecordResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "serviceDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(recordService.search(search, vehicleId, type, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Summary cards: total records, total cost, this month, upcoming (30 days), overdue")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/stats")
    public Response<MaintenanceRecordStatsDto> stats() {
        return Response.success(recordService.stats());
    }

    @Operation(summary = "Upcoming services: records with a next service date from today, soonest first")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/upcoming")
    public ListResponse<MaintenanceRecordResponseDto> upcoming() {
        return ListResponse.success(recordService.upcomingServices());
    }

    @Operation(summary = "One maintenance record with vehicle details")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/{id}")
    public Response<MaintenanceRecordResponseDto> get(@PathVariable Long id) {
        return Response.success(recordService.getById(id));
    }

    @Operation(summary = "Create a maintenance record")
    @RequiredPermission(PermissionCode.WORKSHOP_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<MaintenanceRecordResponseDto> create(@Valid @RequestBody MaintenanceRecordRequestDto request) {
        return Response.success(recordService.create(request), "Maintenance record created successfully.");
    }

    @Operation(summary = "Update a maintenance record")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PutMapping("/{id}")
    public Response<MaintenanceRecordResponseDto> update(@PathVariable Long id,
                                                         @Valid @RequestBody MaintenanceRecordRequestDto request) {
        return Response.success(recordService.update(id, request), "Maintenance record updated successfully.");
    }

    @Operation(summary = "Delete a maintenance record")
    @RequiredPermission(PermissionCode.WORKSHOP_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        recordService.delete(id);
        return Response.success("Maintenance record deleted successfully.");
    }
}
