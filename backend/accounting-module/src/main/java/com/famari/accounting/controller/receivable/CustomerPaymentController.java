package com.famari.accounting.controller.receivable;

import com.famari.accounting.dto.receivable.CustomerPaymentRequestDto;
import com.famari.accounting.dto.receivable.CustomerPaymentResponseDto;
import com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod;
import com.famari.accounting.service.receivable.CustomerPaymentService;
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
 * Customer payments (PHP AccountingController@storePayment; route accounting.accounts-receivable.payments.store).
 */
@Tag(name = "Accounting - Receivables")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/receivables/payments")
public class CustomerPaymentController {

    private final CustomerPaymentService paymentService;

    @Operation(summary = "Search customer payments (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<CustomerPaymentResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long invoiceId,
            @RequestParam(required = false) CustomerPaymentPaymentMethod paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "paymentDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(paymentService.search(search, customerId, invoiceId, paymentMethod, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One customer payment")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<CustomerPaymentResponseDto> get(@PathVariable Long id) {
        return Response.success(paymentService.getById(id));
    }

    @Operation(summary = "Record a payment against an invoice")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<CustomerPaymentResponseDto> create(@Valid @RequestBody CustomerPaymentRequestDto request) {
        return Response.success(paymentService.create(request), "Payment recorded successfully.");
    }
}
