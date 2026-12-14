package com.famari.inventory.controller.movement;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.inventory.dto.movement.StockMovementRequestDto;
import com.famari.inventory.dto.movement.StockMovementResponseDto;
import com.famari.inventory.enums.movement.StockMovementType;
import com.famari.inventory.service.movement.StockMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Stock movements (PHP inventory/movements routes, InventoryController movements/storeMovement).
 * Recording a movement changes the item's stock in the same transaction.
 */
@Tag(name = "Inventory - Stock Movements")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/inventory/movements")
public class StockMovementController {

    private final StockMovementService movementService;

    @Operation(summary = "Search movements (paged); filter by item, type and date range")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping
    public PageResponse<StockMovementResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long inventoryItemId,
            @RequestParam(required = false) StockMovementType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "movementDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(movementService.search(search, inventoryItemId, type, dateFrom, dateTo,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One movement")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping("/{id}")
    public Response<StockMovementResponseDto> get(@PathVariable Long id) {
        return Response.success(movementService.getById(id));
    }

    @Operation(summary = "Record a stock in / out / adjustment and update the item's stock")
    @RequiredPermission(PermissionCode.INVENTORY_ADJUST)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<StockMovementResponseDto> create(@Valid @RequestBody StockMovementRequestDto request) {
        return Response.success(movementService.create(request), "Stock movement recorded successfully.");
    }
}
