package com.famari.finance.controller.income;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.finance.dto.income.IncomeFilterDto;
import com.famari.finance.dto.income.IncomeRequestDto;
import com.famari.finance.dto.income.IncomeResponseDto;
import com.famari.finance.dto.income.IncomeSummaryDto;
import com.famari.finance.dto.payment.PaymentRequestDto;
import com.famari.finance.enums.income.IncomeCategory;
import com.famari.finance.enums.income.IncomeIncomeType;
import com.famari.finance.enums.income.IncomePaymentStatus;
import com.famari.finance.service.income.IncomeService;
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
 * Income management (PHP FinanceController income, storeIncome, updateIncome, destroyIncome, recordIncomePayment).
 */
@Tag(name = "Finance - Income")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/finance/income")
public class IncomeController {

    private final IncomeService incomeService;

    @Operation(summary = "Search income records (paged, newest income date first)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping
    public PageResponse<IncomeResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) IncomeCategory category,
            @RequestParam(required = false) IncomePaymentStatus status,
            @RequestParam(required = false) IncomeIncomeType incomeType,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Boolean isRecurring,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "incomeDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        IncomeFilterDto filter = IncomeFilterDto.builder()
                .search(search)
                .category(category)
                .status(status)
                .incomeType(incomeType)
                .customerId(customerId)
                .isRecurring(isRecurring)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .build();
        return PageResponse.success(incomeService.search(filter, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Income stat cards: total, pending, overdue, received")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/summary")
    public Response<IncomeSummaryDto> summary() {
        return Response.success(incomeService.summary());
    }

    @Operation(summary = "One income record")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/{id}")
    public Response<IncomeResponseDto> get(@PathVariable Long id) {
        return Response.success(incomeService.getById(id));
    }

    @Operation(summary = "Record income (number, net amount and next occurrence are calculated)")
    @RequiredPermission(PermissionCode.FINANCE_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<IncomeResponseDto> create(@Valid @RequestBody IncomeRequestDto request) {
        return Response.success(incomeService.create(request), "Income record created successfully.");
    }

    @Operation(summary = "Update an income record (amount due is recalculated)")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PutMapping("/{id}")
    public Response<IncomeResponseDto> update(@PathVariable Long id, @Valid @RequestBody IncomeRequestDto request) {
        return Response.success(incomeService.update(id, request), "Income record updated successfully.");
    }

    @Operation(summary = "Delete an income record")
    @RequiredPermission(PermissionCode.FINANCE_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        incomeService.delete(id);
        return Response.success("Income record deleted successfully.");
    }

    @Operation(summary = "Record a payment received (partial or full)")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PostMapping("/{id}/payment")
    public Response<IncomeResponseDto> recordPayment(@PathVariable Long id, @Valid @RequestBody PaymentRequestDto request) {
        return Response.success(incomeService.recordPayment(id, request), "Payment recorded successfully.");
    }

    @Operation(summary = "Create the next occurrence of a recurring income (returns the new record)")
    @RequiredPermission(PermissionCode.FINANCE_CREATE)
    @PostMapping("/{id}/next-occurrence")
    @ResponseStatus(HttpStatus.CREATED)
    public Response<IncomeResponseDto> createNextOccurrence(@PathVariable Long id) {
        return Response.success(incomeService.createNextOccurrence(id), "Next occurrence created successfully.");
    }
}
