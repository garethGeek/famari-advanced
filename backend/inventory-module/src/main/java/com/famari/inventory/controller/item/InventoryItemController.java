package com.famari.inventory.controller.item;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.inventory.dto.item.InventoryItemRequestDto;
import com.famari.inventory.dto.item.InventoryItemResponseDto;
import com.famari.inventory.dto.item.InventoryStatsResponseDto;
import com.famari.inventory.enums.item.InventoryItemStatus;
import com.famari.inventory.enums.item.StockLevel;
import com.famari.inventory.service.item.InventoryItemService;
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
 * Inventory items (PHP inventory/items routes, InventoryController items/storeItem/showItem/updateItem/destroyItem).
 */
@Tag(name = "Inventory - Items")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/inventory/items")
public class InventoryItemController {

    private final InventoryItemService itemService;

    @Operation(summary = "Search items (paged); filter by category, status, stock level and supplier")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping
    public PageResponse<InventoryItemResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) InventoryItemStatus status,
            @RequestParam(required = false) StockLevel stockLevel,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(itemService.search(search, category, status, stockLevel, supplierId,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Active items for dropdowns (code = item code)")
    @RequiredPermission({PermissionCode.INVENTORY_VIEW, PermissionCode.WORKSHOP_VIEW})
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(@RequestParam(required = false) String search) {
        return ListResponse.success(itemService.lookup(search));
    }

    @Operation(summary = "Item counts, low/out of stock counts and stock value")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping("/stats")
    public Response<InventoryStatsResponseDto> stats() {
        return Response.success(itemService.stats());
    }

    @Operation(summary = "Categories already used by items")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping("/categories")
    public ListResponse<String> categories() {
        return ListResponse.success(itemService.categories());
    }

    @Operation(summary = "One item")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping("/{id}")
    public Response<InventoryItemResponseDto> get(@PathVariable Long id) {
        return Response.success(itemService.getById(id));
    }

    @Operation(summary = "Create an item (a quantity above zero is recorded as opening stock)")
    @RequiredPermission(PermissionCode.INVENTORY_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<InventoryItemResponseDto> create(@Valid @RequestBody InventoryItemRequestDto request) {
        return Response.success(itemService.create(request), "Item created successfully.");
    }

    @Operation(summary = "Update an item (a changed quantity is recorded as a stock adjustment)")
    @RequiredPermission(PermissionCode.INVENTORY_EDIT)
    @PutMapping("/{id}")
    public Response<InventoryItemResponseDto> update(@PathVariable Long id, @Valid @RequestBody InventoryItemRequestDto request) {
        return Response.success(itemService.update(id, request), "Item updated successfully.");
    }

    @Operation(summary = "Delete an item and its stock movements")
    @RequiredPermission(PermissionCode.INVENTORY_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return Response.success("Item deleted successfully.");
    }
}
