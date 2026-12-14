package com.famari.accounting.controller.currency;

import com.famari.accounting.dto.currency.CurrencyRequestDto;
import com.famari.accounting.dto.currency.CurrencyResponseDto;
import com.famari.accounting.service.currency.CurrencyService;
import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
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
 * Currencies (PHP AccountingController@currencyManagement; route accounting.currency.index).
 */
@Tag(name = "Accounting - Currencies")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/currencies")
public class CurrencyController {

    private final CurrencyService currencyService;

    @Operation(summary = "All currencies with their latest exchange rate")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public ListResponse<CurrencyResponseDto> list(@RequestParam(required = false) Boolean isActive) {
        return ListResponse.success(currencyService.list(isActive));
    }

    @Operation(summary = "Active currencies for dropdowns (code = currency code)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup() {
        return ListResponse.success(currencyService.lookup());
    }

    @Operation(summary = "One currency")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<CurrencyResponseDto> get(@PathVariable Long id) {
        return Response.success(currencyService.getById(id));
    }

    @Operation(summary = "Create a currency (only one base currency)")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<CurrencyResponseDto> create(@Valid @RequestBody CurrencyRequestDto request) {
        return Response.success(currencyService.create(request), "Currency created successfully.");
    }

    @Operation(summary = "Update a currency")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PutMapping("/{id}")
    public Response<CurrencyResponseDto> update(@PathVariable Long id, @Valid @RequestBody CurrencyRequestDto request) {
        return Response.success(currencyService.update(id, request), "Currency updated successfully.");
    }

    @Operation(summary = "Delete a currency without exchange rates (never the base currency)")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        currencyService.delete(id);
        return Response.success("Currency deleted successfully.");
    }
}
