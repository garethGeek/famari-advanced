package com.famari.customer.controller.customer;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.customer.dto.customer.CustomerRequestDto;
import com.famari.customer.dto.customer.CustomerResponseDto;
import com.famari.customer.enums.customer.CustomerStatus;
import com.famari.customer.enums.customer.CustomerType;
import com.famari.customer.service.customer.CustomerService;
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
 * Customers (PHP CustomerController, routes customers.*).
 */
@Tag(name = "Customers")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/customers")
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "Search customers (paged, newest first by default)")
    @RequiredPermission(PermissionCode.CUSTOMERS_VIEW)
    @GetMapping
    public PageResponse<CustomerResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CustomerType type,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(customerService.search(search, type, status, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Customers for dropdowns (code = customer type)")
    @RequiredPermission(PermissionCode.CUSTOMERS_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CustomerStatus status) {
        return ListResponse.success(customerService.lookup(search, status));
    }

    @Operation(summary = "One customer with the number of orders")
    @RequiredPermission(PermissionCode.CUSTOMERS_VIEW)
    @GetMapping("/{id}")
    public Response<CustomerResponseDto> get(@PathVariable Long id) {
        return Response.success(customerService.getById(id));
    }

    @Operation(summary = "Create a customer")
    @RequiredPermission(PermissionCode.CUSTOMERS_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<CustomerResponseDto> create(@Valid @RequestBody CustomerRequestDto request) {
        return Response.success(customerService.create(request), "Customer created successfully.");
    }

    @Operation(summary = "Update a customer")
    @RequiredPermission(PermissionCode.CUSTOMERS_EDIT)
    @PutMapping("/{id}")
    public Response<CustomerResponseDto> update(@PathVariable Long id, @Valid @RequestBody CustomerRequestDto request) {
        return Response.success(customerService.update(id, request), "Customer updated successfully.");
    }

    @Operation(summary = "Delete a customer (blocked while it has orders or trips)")
    @RequiredPermission(PermissionCode.CUSTOMERS_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return Response.success("Customer deleted successfully.");
    }
}
