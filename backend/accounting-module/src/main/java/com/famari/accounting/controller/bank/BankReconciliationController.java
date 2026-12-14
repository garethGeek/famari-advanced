package com.famari.accounting.controller.bank;

import com.famari.accounting.dto.bank.BankReconciliationRequestDto;
import com.famari.accounting.dto.bank.BankReconciliationResponseDto;
import com.famari.accounting.enums.bank.BankReconciliationStatus;
import com.famari.accounting.service.bank.BankReconciliationService;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Bank reconciliations (PHP AccountingController@bankReconciliation; route accounting.bank-cash.reconciliation).
 */
@Tag(name = "Accounting - Bank & Cash")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/reconciliations")
public class BankReconciliationController {

    private final BankReconciliationService reconciliationService;

    @Operation(summary = "Search reconciliations (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<BankReconciliationResponseDto> list(
            @RequestParam(required = false) Long bankAccountId,
            @RequestParam(required = false) BankReconciliationStatus status,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "reconciliationDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(reconciliationService.search(bankAccountId, status, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One reconciliation")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<BankReconciliationResponseDto> get(@PathVariable Long id) {
        return Response.success(reconciliationService.getById(id));
    }

    @Operation(summary = "Start a reconciliation (book vs statement balance)")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<BankReconciliationResponseDto> create(@Valid @RequestBody BankReconciliationRequestDto request) {
        return Response.success(reconciliationService.create(request), "Reconciliation created successfully.");
    }

    @Operation(summary = "Complete a balanced reconciliation and mark its transactions reconciled")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PostMapping("/{id}/complete")
    public Response<BankReconciliationResponseDto> complete(@PathVariable Long id) {
        return Response.success(reconciliationService.complete(id), "Reconciliation completed successfully.");
    }

    @Operation(summary = "Delete a draft reconciliation")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        reconciliationService.delete(id);
        return Response.success("Reconciliation deleted successfully.");
    }
}
