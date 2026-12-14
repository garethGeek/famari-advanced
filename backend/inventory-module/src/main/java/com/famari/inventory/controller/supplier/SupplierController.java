package com.famari.inventory.controller.supplier;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.inventory.dto.supplier.SupplierRequestDto;
import com.famari.inventory.dto.supplier.SupplierResponseDto;
import com.famari.inventory.enums.supplier.SupplierStatus;
import com.famari.inventory.service.supplier.SupplierService;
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
 * Suppliers (PHP inventory/suppliers routes, InventoryController suppliers/storeSupplier and the
 * show/edit/update/destroy actions that had views but no routes).
 */
@Tag(name = "Inventory - Suppliers")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/inventory/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    @Operation(summary = "Search suppliers (paged)")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping
    public PageResponse<SupplierResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SupplierStatus status,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(supplierService.search(search, status, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Active suppliers for dropdowns (code = tax number)")
    @RequiredPermission({PermissionCode.INVENTORY_VIEW, PermissionCode.ACCOUNTING_VIEW})
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(@RequestParam(required = false) String search) {
        return ListResponse.success(supplierService.lookup(search));
    }

    @Operation(summary = "One supplier with the number of linked items")
    @RequiredPermission(PermissionCode.INVENTORY_VIEW)
    @GetMapping("/{id}")
    public Response<SupplierResponseDto> get(@PathVariable Long id) {
        return Response.success(supplierService.getById(id));
    }

    @Operation(summary = "Create a supplier")
    @RequiredPermission(PermissionCode.INVENTORY_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<SupplierResponseDto> create(@Valid @RequestBody SupplierRequestDto request) {
        return Response.success(supplierService.create(request), "Supplier created successfully.");
    }

    @Operation(summary = "Update a supplier")
    @RequiredPermission(PermissionCode.INVENTORY_EDIT)
    @PutMapping("/{id}")
    public Response<SupplierResponseDto> update(@PathVariable Long id, @Valid @RequestBody SupplierRequestDto request) {
        return Response.success(supplierService.update(id, request), "Supplier updated successfully.");
    }

    @Operation(summary = "Delete a supplier (refused while items are linked to it)")
    @RequiredPermission(PermissionCode.INVENTORY_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        supplierService.delete(id);
        return Response.success("Supplier deleted successfully.");
    }
}
