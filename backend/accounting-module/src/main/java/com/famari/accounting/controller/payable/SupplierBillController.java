package com.famari.accounting.controller.payable;

import com.famari.accounting.dto.payable.PayableSummaryDto;
import com.famari.accounting.dto.payable.SupplierBillRequestDto;
import com.famari.accounting.dto.payable.SupplierBillResponseDto;
import com.famari.accounting.enums.payable.SupplierBillStatus;
import com.famari.accounting.service.payable.SupplierBillService;
import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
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
 * Supplier bills (PHP AccountingController@accountsPayable, @storeBill;
 * routes accounting.accounts-payable.index, accounting.accounts-payable.bills.store).
 */
@Tag(name = "Accounting - Payables")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/payables/bills")
public class SupplierBillController {

    private final SupplierBillService billService;

    @Operation(summary = "Search supplier bills (outstandingOnly = AP index list, by due date)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<SupplierBillResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SupplierBillStatus status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(defaultValue = "false") boolean outstandingOnly,
            @RequestParam(defaultValue = "false") boolean overdueOnly,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "dueDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(billService.search(search, status, supplierId, outstandingOnly, overdueOnly, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Outstanding, overdue, paid this month and due this week (AP index cards)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/summary")
    public Response<PayableSummaryDto> summary() {
        return Response.success(billService.summary());
    }

    @Operation(summary = "One bill with lines and payments")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<SupplierBillResponseDto> get(@PathVariable Long id) {
        return Response.success(billService.getById(id));
    }

    @Operation(summary = "Create a supplier bill")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<SupplierBillResponseDto> create(@Valid @RequestBody SupplierBillRequestDto request) {
        return Response.success(billService.create(request), "Bill created successfully.");
    }
}
