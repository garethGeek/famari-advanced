package com.famari.finance.controller.expense;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.finance.dto.expense.ExpenseFilterDto;
import com.famari.finance.dto.expense.ExpenseRequestDto;
import com.famari.finance.dto.expense.ExpenseResponseDto;
import com.famari.finance.dto.expense.ExpenseSummaryDto;
import com.famari.finance.enums.expense.ExpensePaymentMethod;
import com.famari.finance.service.expense.ExpenseService;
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
 * Expenses (PHP FinanceController expenses, storeExpense, showExpense, updateExpense, destroyExpense).
 */
@Tag(name = "Finance - Expenses")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/finance/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    @Operation(summary = "Search expenses (paged, newest expense date first)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping
    public PageResponse<ExpenseResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) ExpensePaymentMethod paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "expenseDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        ExpenseFilterDto filter = ExpenseFilterDto.builder()
                .search(search)
                .category(category)
                .vehicleId(vehicleId)
                .paymentMethod(paymentMethod)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .build();
        return PageResponse.success(expenseService.search(filter, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Expense stat cards (total, this month, monthly average, count) and totals per category")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/summary")
    public Response<ExpenseSummaryDto> summary() {
        return Response.success(expenseService.summary());
    }

    @Operation(summary = "One expense")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/{id}")
    public Response<ExpenseResponseDto> get(@PathVariable Long id) {
        return Response.success(expenseService.getById(id));
    }

    @Operation(summary = "Record an expense")
    @RequiredPermission(PermissionCode.FINANCE_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<ExpenseResponseDto> create(@Valid @RequestBody ExpenseRequestDto request) {
        return Response.success(expenseService.create(request), "Expense recorded successfully.");
    }

    @Operation(summary = "Update an expense")
    @RequiredPermission(PermissionCode.FINANCE_EDIT)
    @PutMapping("/{id}")
    public Response<ExpenseResponseDto> update(@PathVariable Long id, @Valid @RequestBody ExpenseRequestDto request) {
        return Response.success(expenseService.update(id, request), "Expense updated successfully.");
    }

    @Operation(summary = "Delete an expense")
    @RequiredPermission(PermissionCode.FINANCE_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        expenseService.delete(id);
        return Response.success("Expense deleted successfully.");
    }
}
