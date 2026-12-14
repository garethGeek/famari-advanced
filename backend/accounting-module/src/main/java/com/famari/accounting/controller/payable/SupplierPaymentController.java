package com.famari.accounting.controller.payable;

import com.famari.accounting.dto.payable.SupplierPaymentRequestDto;
import com.famari.accounting.dto.payable.SupplierPaymentResponseDto;
import com.famari.accounting.enums.payable.SupplierPaymentPaymentMethod;
import com.famari.accounting.service.payable.SupplierPaymentService;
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
 * Supplier payments (PHP AccountingController@storeSupplierPayment; route accounting.accounts-payable.payments.store).
 */
@Tag(name = "Accounting - Payables")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/payables/payments")
public class SupplierPaymentController {

    private final SupplierPaymentService paymentService;

    @Operation(summary = "Search supplier payments (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<SupplierPaymentResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Long billId,
            @RequestParam(required = false) SupplierPaymentPaymentMethod paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "paymentDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(paymentService.search(search, supplierId, billId, paymentMethod, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One supplier payment")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<SupplierPaymentResponseDto> get(@PathVariable Long id) {
        return Response.success(paymentService.getById(id));
    }

    @Operation(summary = "Record a payment against a supplier bill")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<SupplierPaymentResponseDto> create(@Valid @RequestBody SupplierPaymentRequestDto request) {
        return Response.success(paymentService.create(request), "Payment recorded successfully.");
    }
}
