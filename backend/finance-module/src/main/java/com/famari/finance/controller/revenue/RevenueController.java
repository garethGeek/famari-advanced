package com.famari.finance.controller.revenue;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.finance.dto.payment.PaymentRequestDto;
import com.famari.finance.dto.revenue.RevenueFilterDto;
import com.famari.finance.dto.revenue.RevenueRequestDto;
import com.famari.finance.dto.revenue.RevenueResponseDto;
import com.famari.finance.dto.revenue.RevenueSummaryDto;
import com.famari.finance.enums.revenue.RevenueCategory;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
import com.famari.finance.service.revenue.RevenueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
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

/**
 * Revenue (PHP FinanceController revenue, storeRevenue, showRevenue, updateRevenue, destroyRevenue, recordRevenuePayment).
 */
@Tag(name = "Finance - Revenue")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/finance/revenue")
public class RevenueController {

    private final RevenueService revenueService;

    @Operation(summary = "Search revenue records (paged, newest revenue date first)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping
    public PageResponse<RevenueResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) RevenueCategory category,
            @RequestParam(required = false) RevenuePaymentStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "revenueDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        RevenueFilterDto filter = RevenueFilterDto.builder()
                .search(search)
                .category(category)
                .status(status)
                .customerId(customerId)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .build();
        return PageResponse.success(revenueService.search(filter, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Revenue stat cards: total, pending, overdue, received")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/summary")
    public Response<RevenueSummaryDto> summary() {
        return Response.success(revenueService.summary());
    }

    @Operation(summary = "One revenue record")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/{id}")
    public Response<RevenueResponseDto> get(@PathVariable Long id) {
        return Response.success(revenueService.getById(id));
    }

    @Operation(summary = "Record revenue (number and total are calculated)")
    @RequiredPermission(PermissionCode.FINANCE_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<RevenueResponseDto> create(@Valid @RequestBody RevenueRequestDto request) {
        return Response.success(revenueService.create(request), "Revenue recorded successfully.");
    }

    @Operation(summary = "Update a revenue record (amount due and status follow the amounts)")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PutMapping("/{id}")
    public Response<RevenueResponseDto> update(@PathVariable Long id, @Valid @RequestBody RevenueRequestDto request) {
        return Response.success(revenueService.update(id, request), "Revenue updated successfully.");
    }

    @Operation(summary = "Delete a revenue record")
    @RequiredPermission(PermissionCode.FINANCE_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        revenueService.delete(id);
        return Response.success("Revenue deleted successfully.");
    }

    @Operation(summary = "Record a payment received (partial or full)")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PostMapping("/{id}/payment")
    public Response<RevenueResponseDto> recordPayment(@PathVariable Long id, @Valid @RequestBody PaymentRequestDto request) {
        return Response.success(revenueService.recordPayment(id, request), "Payment recorded successfully.");
    }
}
