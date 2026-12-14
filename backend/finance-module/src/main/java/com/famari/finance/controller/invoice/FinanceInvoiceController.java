package com.famari.finance.controller.invoice;

import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.finance.dto.invoice.InvoiceFilterDto;
import com.famari.finance.dto.invoice.InvoicePaymentRequestDto;
import com.famari.finance.dto.invoice.InvoiceRequestDto;
import com.famari.finance.dto.invoice.InvoiceResponseDto;
import com.famari.finance.dto.invoice.InvoiceSummaryDto;
import com.famari.finance.service.invoice.FinanceInvoiceService;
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
 * Customer invoices from the finance menu (PHP FinanceController invoices, storeInvoice, showInvoice, updateInvoice,
 * destroyInvoice, showInvoicePaymentForm, recordInvoicePayment, printInvoice, printInvoiceCompact, downloadInvoicePDF).
 * The print / PDF pages use GET /{id}.
 */
@Tag(name = "Finance - Invoices")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/finance/invoices")
public class FinanceInvoiceController {

    private final FinanceInvoiceService invoiceService;

    @Operation(summary = "Search invoices (paged, newest invoice date first)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping
    public PageResponse<InvoiceResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CustomerInvoiceStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "invoiceDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        InvoiceFilterDto filter = InvoiceFilterDto.builder()
                .search(search)
                .status(status)
                .customerId(customerId)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .build();
        return PageResponse.success(invoiceService.search(filter, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Invoice stat cards: total invoiced, pending, overdue, paid")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/summary")
    public Response<InvoiceSummaryDto> summary() {
        return Response.success(invoiceService.summary());
    }

    @Operation(summary = "One invoice with line items and payments (also used by the print and payment pages)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/{id}")
    public Response<InvoiceResponseDto> get(@PathVariable Long id) {
        return Response.success(invoiceService.getById(id));
    }

    @Operation(summary = "Create an invoice with line items (number and totals are calculated)")
    @RequiredPermission(PermissionCode.FINANCE_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<InvoiceResponseDto> create(@Valid @RequestBody InvoiceRequestDto request) {
        return Response.success(invoiceService.create(request), "Invoice created successfully.");
    }

    @Operation(summary = "Update an invoice; the line items are replaced and the totals recalculated")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PutMapping("/{id}")
    public Response<InvoiceResponseDto> update(@PathVariable Long id, @Valid @RequestBody InvoiceRequestDto request) {
        return Response.success(invoiceService.update(id, request), "Invoice updated successfully.");
    }

    @Operation(summary = "Delete an invoice and its line items (blocked when payments exist)")
    @RequiredPermission(PermissionCode.FINANCE_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        invoiceService.delete(id);
        return Response.success("Invoice deleted successfully.");
    }

    @Operation(summary = "Record a customer payment on the invoice (partial or full)")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PostMapping("/{id}/payment")
    public Response<InvoiceResponseDto> recordPayment(@PathVariable Long id,
                                                      @Valid @RequestBody InvoicePaymentRequestDto request) {
        return Response.success(invoiceService.recordPayment(id, request), "Payment recorded successfully.");
    }
}
