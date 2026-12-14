package com.famari.workshop.controller.schedule;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.DateUtil;
import com.famari.common.util.PageUtil;
import com.famari.workshop.dto.schedule.MaintenanceScheduleCreateRequestDto;
import com.famari.workshop.dto.schedule.MaintenanceScheduleResponseDto;
import com.famari.workshop.dto.schedule.MaintenanceScheduleUpdateRequestDto;
import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
import com.famari.workshop.service.schedule.MaintenanceScheduleService;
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
 * Maintenance schedules (PHP WorkshopController::schedules / ::storeSchedule; routes workshop.schedules.*).
 * The upcoming services table of the same PHP page is GET /workshop/maintenance-records/upcoming.
 */
@Tag(name = "Workshop - Maintenance Schedules")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/schedules")
public class MaintenanceScheduleController {

    private final MaintenanceScheduleService scheduleService;

    @Operation(summary = "Search maintenance schedules (paged, earliest first)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping
    public PageResponse<MaintenanceScheduleResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) MaintenanceScheduleStatus status,
            @RequestParam(required = false) MaintenanceSchedulePriority priority,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "scheduledDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(scheduleService.search(search, vehicleId, status, priority,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One maintenance schedule")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/{id}")
    public Response<MaintenanceScheduleResponseDto> get(@PathVariable Long id) {
        return Response.success(scheduleService.getById(id));
    }

    @Operation(summary = "Schedule a maintenance (next service date calculated from the type)")
    @RequiredPermission(PermissionCode.WORKSHOP_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<MaintenanceScheduleResponseDto> create(@Valid @RequestBody MaintenanceScheduleCreateRequestDto request) {
        MaintenanceScheduleResponseDto dto = scheduleService.create(request);
        return Response.success(dto, "Maintenance schedule created successfully. Next service scheduled for "
                + dto.getNextServiceDate().format(DateUtil.DISPLAY_DATE) + ".");
    }

    @Operation(summary = "Update a maintenance schedule (including its status)")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PutMapping("/{id}")
    public Response<MaintenanceScheduleResponseDto> update(@PathVariable Long id,
                                                           @Valid @RequestBody MaintenanceScheduleUpdateRequestDto request) {
        return Response.success(scheduleService.update(id, request), "Maintenance schedule updated successfully.");
    }

    @Operation(summary = "Delete a maintenance schedule")
    @RequiredPermission(PermissionCode.WORKSHOP_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        scheduleService.delete(id);
        return Response.success("Maintenance schedule deleted successfully.");
    }
}
