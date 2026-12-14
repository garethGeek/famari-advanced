package com.famari.workshop.controller.sparepart;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.workshop.dto.sparepart.SparePartRequestDto;
import com.famari.workshop.dto.sparepart.SparePartResponseDto;
import com.famari.workshop.dto.sparepart.SparePartStatsDto;
import com.famari.workshop.dto.sparepart.StockAdjustmentRequestDto;
import com.famari.workshop.enums.sparepart.SparePartStatus;
import com.famari.workshop.enums.sparepart.SparePartStockStatus;
import com.famari.workshop.service.sparepart.SparePartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
 * Spare parts inventory (PHP MaintenanceWorkflowController::partsIndex / ::storePart; routes maintenance.parts.*).
 */
@Tag(name = "Workshop - Spare Parts")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/spare-parts")
public class SparePartController {

    private final SparePartService sparePartService;

    @Operation(summary = "Search spare parts (paged, by name)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping
    public PageResponse<SparePartResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) SparePartStockStatus stockStatus,
            @RequestParam(required = false) SparePartStatus status,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(sparePartService.search(search, category, stockStatus, status, inStock,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Summary cards: total, in stock, low stock, out of stock")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/stats")
    public Response<SparePartStatsDto> stats() {
        return Response.success(sparePartService.stats());
    }

    @Operation(summary = "Active spare parts for dropdowns (inStock=true: stock above zero)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(@RequestParam(required = false) Boolean inStock) {
        return ListResponse.success(sparePartService.lookup(inStock));
    }

    @Operation(summary = "One spare part")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/{id}")
    public Response<SparePartResponseDto> get(@PathVariable Long id) {
        return Response.success(sparePartService.getById(id));
    }

    @Operation(summary = "Create a spare part")
    @RequiredPermission(PermissionCode.WORKSHOP_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<SparePartResponseDto> create(@Valid @RequestBody SparePartRequestDto request) {
        return Response.success(sparePartService.create(request), "Spare part created successfully.");
    }

    @Operation(summary = "Edit a spare part (stock is changed with adjust-stock)")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PutMapping("/{id}")
    public Response<SparePartResponseDto> update(@PathVariable Long id, @Valid @RequestBody SparePartRequestDto request) {
        return Response.success(sparePartService.update(id, request), "Spare part updated successfully.");
    }

    @Operation(summary = "Add or remove stock with a reason (purchase, used, damaged, returned, adjustment)")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PostMapping("/{id}/adjust-stock")
    public Response<SparePartResponseDto> adjustStock(@PathVariable Long id,
                                                      @Valid @RequestBody StockAdjustmentRequestDto request) {
        return Response.success(sparePartService.adjustStock(id, request), "Stock updated successfully.");
    }
}
