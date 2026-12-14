package com.famari.accounting.controller.account;

import com.famari.accounting.dto.account.ChartOfAccountRequestDto;
import com.famari.accounting.dto.account.ChartOfAccountResponseDto;
import com.famari.accounting.dto.account.ChartOfAccountSummaryDto;
import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.service.account.ChartOfAccountService;
import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Chart of accounts (PHP AccountingController@chartOfAccounts, @createAccount, @storeAccount;
 * routes accounting.chart-of-accounts.*).
 */
@Tag(name = "Accounting - Chart of Accounts")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/accounts")
public class ChartOfAccountController {

    private final ChartOfAccountService accountService;

    @Operation(summary = "Search accounts (paged, by account code by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<ChartOfAccountResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ChartOfAccountAccountType accountType,
            @RequestParam(required = false) ChartOfAccountAccountSubtype accountSubtype,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Long parentAccountId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "accountCode") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(accountService.search(search, accountType, accountSubtype, isActive, parentAccountId,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Accounts for dropdowns (name = code - name, code = account code)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(
            @RequestParam(required = false) ChartOfAccountAccountType accountType,
            @RequestParam(required = false) ChartOfAccountAccountSubtype accountSubtype,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(defaultValue = "false") boolean topLevelOnly) {
        return ListResponse.success(accountService.lookup(accountType, accountSubtype, activeOnly, topLevelOnly));
    }

    @Operation(summary = "Balance totals per account type (chart of accounts cards)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/summary")
    public Response<ChartOfAccountSummaryDto> summary() {
        return Response.success(accountService.summary());
    }

    @Operation(summary = "One account")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<ChartOfAccountResponseDto> get(@PathVariable Long id) {
        return Response.success(accountService.getById(id));
    }

    @Operation(summary = "Create an account")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<ChartOfAccountResponseDto> create(@Valid @RequestBody ChartOfAccountRequestDto request) {
        return Response.success(accountService.create(request), "Account created successfully.");
    }

    @Operation(summary = "Update an account (system accounts keep their code and type)")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PutMapping("/{id}")
    public Response<ChartOfAccountResponseDto> update(@PathVariable Long id, @Valid @RequestBody ChartOfAccountRequestDto request) {
        return Response.success(accountService.update(id, request), "Account updated successfully.");
    }

    @Operation(summary = "Delete an account (blocked for system accounts and accounts in use)")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        accountService.delete(id);
        return Response.success("Account deleted successfully.");
    }
}
