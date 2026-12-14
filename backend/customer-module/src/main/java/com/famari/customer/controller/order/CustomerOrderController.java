package com.famari.customer.controller.order;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.customer.dto.order.CustomerOrderRequestDto;
import com.famari.customer.dto.order.CustomerOrderResponseDto;
import com.famari.customer.enums.order.CustomerOrderStatus;
import com.famari.customer.service.order.CustomerOrderService;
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
 * Customer orders (PHP CustomerController order actions, routes customers.orders.*).
 */
@Tag(name = "Customer Orders")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/orders")
public class CustomerOrderController {

    private final CustomerOrderService orderService;

    @Operation(summary = "Search orders (paged, newest first by default)")
    @RequiredPermission(PermissionCode.CUSTOMERS_VIEW)
    @GetMapping
    public PageResponse<CustomerOrderResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CustomerOrderStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(orderService.search(search, status, customerId, pickupFrom, pickupTo,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Orders being handled (confirmed or in progress), by pickup date")
    @RequiredPermission(PermissionCode.CUSTOMERS_VIEW)
    @GetMapping("/active")
    public ListResponse<CustomerOrderResponseDto> active() {
        return ListResponse.success(orderService.active());
    }

    @Operation(summary = "One order")
    @RequiredPermission(PermissionCode.CUSTOMERS_VIEW)
    @GetMapping("/{id}")
    public Response<CustomerOrderResponseDto> get(@PathVariable Long id) {
        return Response.success(orderService.getById(id));
    }

    @Operation(summary = "Create an order (order number generated when blank)")
    @RequiredPermission(PermissionCode.CUSTOMERS_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<CustomerOrderResponseDto> create(@Valid @RequestBody CustomerOrderRequestDto request) {
        return Response.success(orderService.create(request), "Order created successfully.");
    }

    @Operation(summary = "Update an order")
    @RequiredPermission(PermissionCode.CUSTOMERS_EDIT)
    @PutMapping("/{id}")
    public Response<CustomerOrderResponseDto> update(@PathVariable Long id, @Valid @RequestBody CustomerOrderRequestDto request) {
        return Response.success(orderService.update(id, request), "Order updated successfully.");
    }

    @Operation(summary = "Delete an order")
    @RequiredPermission(PermissionCode.CUSTOMERS_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return Response.success("Order deleted successfully.");
    }
}
