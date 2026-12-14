package com.famari.finance.controller.cashreceipt;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.finance.dto.cashreceipt.CashReceiptFilterDto;
import com.famari.finance.dto.cashreceipt.CashReceiptRequestDto;
import com.famari.finance.dto.cashreceipt.CashReceiptResponseDto;
import com.famari.finance.dto.cashreceipt.CashReceiptSummaryDto;
import com.famari.finance.enums.cashreceipt.CashReceiptPaymentMethod;
import com.famari.finance.enums.cashreceipt.CashReceiptStatus;
import com.famari.finance.service.cashreceipt.CashReceiptService;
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
 * Cash receipts (PHP CashReceiptController resource: index, store, show, update, destroy).
 */
@Tag(name = "Finance - Cash Receipts")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/finance/cash-receipts")
public class CashReceiptController {

    private final CashReceiptService cashReceiptService;

    @Operation(summary = "Search cash receipts (paged, newest receipt date first)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping
    public PageResponse<CashReceiptResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CashReceiptPaymentMethod paymentMethod,
            @RequestParam(required = false) CashReceiptStatus status,
            @RequestParam(required = false) Long bankAccountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "receiptDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        CashReceiptFilterDto filter = CashReceiptFilterDto.builder()
                .search(search)
                .paymentMethod(paymentMethod)
                .status(status)
                .bankAccountId(bankAccountId)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .build();
        return PageResponse.success(cashReceiptService.search(filter, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Cash receipt stat cards (today, this month, pending, total)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/summary")
    public Response<CashReceiptSummaryDto> summary() {
        return Response.success(cashReceiptService.summary());
    }

    @Operation(summary = "One cash receipt")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/{id}")
    public Response<CashReceiptResponseDto> get(@PathVariable Long id) {
        return Response.success(cashReceiptService.getById(id));
    }

    @Operation(summary = "Record a cash receipt (receipt number generated)")
    @RequiredPermission(PermissionCode.FINANCE_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<CashReceiptResponseDto> create(@Valid @RequestBody CashReceiptRequestDto request) {
        return Response.success(cashReceiptService.create(request), "Cash receipt created successfully.");
    }

    @Operation(summary = "Update a cash receipt (receipt number unchanged)")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PutMapping("/{id}")
    public Response<CashReceiptResponseDto> update(@PathVariable Long id,
                                                   @Valid @RequestBody CashReceiptRequestDto request) {
        return Response.success(cashReceiptService.update(id, request), "Cash receipt updated successfully.");
    }

    @Operation(summary = "Delete a cash receipt")
    @RequiredPermission(PermissionCode.FINANCE_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        cashReceiptService.delete(id);
        return Response.success("Cash receipt deleted successfully.");
    }
}
