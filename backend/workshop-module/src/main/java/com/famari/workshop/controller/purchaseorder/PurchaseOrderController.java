package com.famari.workshop.controller.purchaseorder;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.workshop.dto.purchaseorder.PurchaseOrderResponseDto;
import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import com.famari.workshop.service.purchaseorder.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Spare part purchase orders (PHP MaintenanceWorkflowController purchase order actions;
 * routes maintenance.purchase-orders.*).
 */
@Tag(name = "Workshop - Purchase Orders")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @Operation(summary = "Search purchase orders (paged, newest first)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping
    public PageResponse<PurchaseOrderResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PurchaseOrderStatus status,
            @RequestParam(required = false) Long maintenanceRequestId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(purchaseOrderService.search(search, status, maintenanceRequestId,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One purchase order with its spare parts and maintenance request")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/{id}")
    public Response<PurchaseOrderResponseDto> get(@PathVariable Long id) {
        return Response.success(purchaseOrderService.getById(id));
    }

    @Operation(summary = "Approve a pending purchase order")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PostMapping("/{id}/approve")
    public Response<PurchaseOrderResponseDto> approve(@PathVariable Long id) {
        return Response.success(purchaseOrderService.approve(id), "Purchase order approved successfully.");
    }

    @Operation(summary = "Cancel a pending or approved purchase order")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PostMapping("/{id}/cancel")
    public Response<PurchaseOrderResponseDto> cancel(@PathVariable Long id) {
        return Response.success(purchaseOrderService.cancel(id), "Purchase order cancelled successfully.");
    }

    @Operation(summary = "Mark an approved purchase order as ordered from the supplier")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PostMapping("/{id}/order")
    public Response<PurchaseOrderResponseDto> markOrdered(@PathVariable Long id) {
        return Response.success(purchaseOrderService.markOrdered(id), "Purchase order marked as ordered successfully.");
    }

    @Operation(summary = "Receive a purchase order: add to stock and allocate waiting spare part requests")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PostMapping("/{id}/receive")
    public Response<PurchaseOrderResponseDto> receive(@PathVariable Long id) {
        return Response.success(purchaseOrderService.receive(id),
                "Purchase order received and inventory updated successfully.");
    }
}
