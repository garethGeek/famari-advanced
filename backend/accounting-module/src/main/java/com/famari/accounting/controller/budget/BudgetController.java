package com.famari.accounting.controller.budget;

import com.famari.accounting.dto.budget.BudgetRequestDto;
import com.famari.accounting.dto.budget.BudgetResponseDto;
import com.famari.accounting.dto.budget.BudgetSummaryDto;
import com.famari.accounting.enums.budget.BudgetStatus;
import com.famari.accounting.service.budget.BudgetService;
import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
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

import java.time.LocalDate;

/**
 * Budgets (PHP AccountingController@budgetingManagement ... @varianceAnalysis; routes accounting.budgeting.*).
 */
@Tag(name = "Accounting - Budgets")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    @Operation(summary = "Search budgets (paged, newest period first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<BudgetResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BudgetStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(budgetService.search(search, status, from, to, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Budget counts and total (budgeting cards)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/summary")
    public Response<BudgetSummaryDto> summary() {
        return Response.success(budgetService.summary());
    }

    @Operation(summary = "Budget vs actual for every budget")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/variance-analysis")
    public ListResponse<BudgetResponseDto> varianceAnalysis(@RequestParam(required = false) BudgetStatus status) {
        return ListResponse.success(budgetService.varianceAnalysis(status));
    }

    @Operation(summary = "One budget with lines, actuals and variance")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<BudgetResponseDto> get(@PathVariable Long id) {
        return Response.success(budgetService.getById(id));
    }

    @Operation(summary = "Create a budget")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<BudgetResponseDto> create(@Valid @RequestBody BudgetRequestDto request) {
        return Response.success(budgetService.create(request), "Budget created successfully.");
    }

    @Operation(summary = "Update a budget and its lines")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PutMapping("/{id}")
    public Response<BudgetResponseDto> update(@PathVariable Long id, @Valid @RequestBody BudgetRequestDto request) {
        return Response.success(budgetService.update(id, request), "Budget updated successfully.");
    }

    @Operation(summary = "Delete a budget and its lines")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        budgetService.delete(id);
        return Response.success("Budget deleted successfully.");
    }
}
