package com.famari.accounting.controller.receivable;

import com.famari.accounting.dto.receivable.CustomerInvoiceRequestDto;
import com.famari.accounting.dto.receivable.CustomerInvoiceResponseDto;
import com.famari.accounting.dto.receivable.ReceivableSummaryDto;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.accounting.service.receivable.CustomerInvoiceService;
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
 * Customer invoices (PHP AccountingController@accountsReceivable, @storeInvoice;
 * routes accounting.accounts-receivable.index, accounting.accounts-receivable.invoices.store).
 */
@Tag(name = "Accounting - Receivables")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/receivables/invoices")
public class CustomerInvoiceController {

    private final CustomerInvoiceService invoiceService;

    @Operation(summary = "Search customer invoices (outstandingOnly = AR index list)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<CustomerInvoiceResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CustomerInvoiceStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(defaultValue = "false") boolean outstandingOnly,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "dueDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(invoiceService.search(search, status, customerId, outstandingOnly, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Outstanding totals by age (AR index cards)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/summary")
    public Response<ReceivableSummaryDto> summary() {
        return Response.success(invoiceService.summary());
    }

    @Operation(summary = "One invoice with lines and payments")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<CustomerInvoiceResponseDto> get(@PathVariable Long id) {
        return Response.success(invoiceService.getById(id));
    }

    @Operation(summary = "Create a customer invoice")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<CustomerInvoiceResponseDto> create(@Valid @RequestBody CustomerInvoiceRequestDto request) {
        return Response.success(invoiceService.create(request), "Invoice created successfully.");
    }
}
