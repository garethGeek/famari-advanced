package com.famari.fuel.controller.record;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.fuel.dto.record.FuelRecordRequestDto;
import com.famari.fuel.dto.record.FuelRecordResponseDto;
import com.famari.fuel.dto.record.FuelRecordSummaryDto;
import com.famari.fuel.service.record.FuelRecordService;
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
 * Fuel records (PHP FuelController: records, storeRecord, showRecord, updateRecord, destroyRecord).
 */
@Tag(name = "Fuel - Records")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/fuel/records")
public class FuelRecordController {

    private final FuelRecordService fuelRecordService;

    @Operation(summary = "Search fuel records (paged, latest fuel date first by default)")
    @RequiredPermission(PermissionCode.FUEL_VIEW)
    @GetMapping
    public PageResponse<FuelRecordResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long driverId,
            @RequestParam(required = false) String fuelType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "fuelDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(fuelRecordService.search(search, vehicleId, driverId, fuelType, dateFrom, dateTo,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Summary cards: total cost, total liters, this month, average price per liter")
    @RequiredPermission(PermissionCode.FUEL_VIEW)
    @GetMapping("/summary")
    public Response<FuelRecordSummaryDto> summary() {
        return Response.success(fuelRecordService.summary());
    }

    @Operation(summary = "One fuel record")
    @RequiredPermission(PermissionCode.FUEL_VIEW)
    @GetMapping("/{id}")
    public Response<FuelRecordResponseDto> get(@PathVariable Long id) {
        return Response.success(fuelRecordService.getById(id));
    }

    @Operation(summary = "Create a fuel record (total cost = liters x price per liter)")
    @RequiredPermission(PermissionCode.FUEL_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<FuelRecordResponseDto> create(@Valid @RequestBody FuelRecordRequestDto request) {
        FuelRecordResponseDto record = fuelRecordService.create(request);
        return Response.success(record, "Fuel record created successfully. Record ID: " + record.getId());
    }

    @Operation(summary = "Update a fuel record")
    @RequiredPermission(PermissionCode.FUEL_EDIT)
    @PutMapping("/{id}")
    public Response<FuelRecordResponseDto> update(@PathVariable Long id, @Valid @RequestBody FuelRecordRequestDto request) {
        return Response.success(fuelRecordService.update(id, request), "Fuel record updated successfully");
    }

    @Operation(summary = "Delete a fuel record")
    @RequiredPermission(PermissionCode.FUEL_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        fuelRecordService.delete(id);
        return Response.success("Fuel record deleted successfully");
    }
}
