package com.famari.accounting.controller.bank;

import com.famari.accounting.dto.bank.BankAccountRequestDto;
import com.famari.accounting.dto.bank.BankAccountResponseDto;
import com.famari.accounting.dto.bank.BankCashOverviewDto;
import com.famari.accounting.enums.bank.BankAccountAccountType;
import com.famari.accounting.service.bank.BankAccountService;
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
 * Bank and cash accounts (PHP AccountingController@bankCashManagement, @bankAccounts; routes accounting.bank-cash.*).
 */
@Tag(name = "Accounting - Bank & Cash")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/bank-accounts")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    @Operation(summary = "Search bank accounts (paged)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<BankAccountResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BankAccountAccountType accountType,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String currency,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "accountName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(bankAccountService.search(search, accountType, isActive, currency,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Bank accounts for dropdowns (code = currency)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(@RequestParam(defaultValue = "true") boolean activeOnly) {
        return ListResponse.success(bankAccountService.lookup(activeOnly));
    }

    @Operation(summary = "Bank & cash overview: active accounts, recent transactions, month inflows/outflows")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/overview")
    public Response<BankCashOverviewDto> overview(@RequestParam(required = false) Long bankAccountId) {
        return Response.success(bankAccountService.overview(bankAccountId));
    }

    @Operation(summary = "One bank account")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<BankAccountResponseDto> get(@PathVariable Long id) {
        return Response.success(bankAccountService.getById(id));
    }

    @Operation(summary = "Create a bank account")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<BankAccountResponseDto> create(@Valid @RequestBody BankAccountRequestDto request) {
        return Response.success(bankAccountService.create(request), "Bank account created successfully.");
    }

    @Operation(summary = "Update a bank account")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PutMapping("/{id}")
    public Response<BankAccountResponseDto> update(@PathVariable Long id, @Valid @RequestBody BankAccountRequestDto request) {
        return Response.success(bankAccountService.update(id, request), "Bank account updated successfully.");
    }

    @Operation(summary = "Make the account the default one of its currency")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PostMapping("/{id}/set-default")
    public Response<BankAccountResponseDto> setDefault(@PathVariable Long id) {
        return Response.success(bankAccountService.setDefault(id), "Default bank account updated.");
    }

    @Operation(summary = "Delete a bank account without transactions, payments or reconciliations")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        bankAccountService.delete(id);
        return Response.success("Bank account deleted successfully.");
    }
}
