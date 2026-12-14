package com.famari.accounting.controller.tax;

import com.famari.accounting.dto.tax.TaxCalculationDto;
import com.famari.accounting.dto.tax.TaxConfigurationRequestDto;
import com.famari.accounting.dto.tax.TaxConfigurationResponseDto;
import com.famari.accounting.dto.tax.TaxTransactionResponseDto;
import com.famari.accounting.enums.tax.TaxConfigurationTaxType;
import com.famari.accounting.enums.tax.TaxTransactionTransactionType;
import com.famari.accounting.service.tax.TaxConfigurationService;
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

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Taxes (PHP AccountingController@taxConfigurations, @taxTransactions, @taxReports; routes accounting.tax.*).
 */
@Tag(name = "Accounting - Taxes")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/taxes")
public class TaxConfigurationController {

    private final TaxConfigurationService taxService;

    @Operation(summary = "Search tax configurations (paged, by name by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<TaxConfigurationResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TaxConfigurationTaxType taxType,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "taxName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(taxService.search(search, taxType, isActive, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Taxes in effect today for dropdowns (code = tax code)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup() {
        return ListResponse.success(taxService.lookup());
    }

    @Operation(summary = "Tax transactions (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/transactions")
    public PageResponse<TaxTransactionResponseDto> transactions(
            @RequestParam(required = false) Long taxConfigurationId,
            @RequestParam(required = false) TaxTransactionTransactionType transactionType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "transactionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(taxService.transactions(taxConfigurationId, transactionType, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One tax configuration")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<TaxConfigurationResponseDto> get(@PathVariable Long id) {
        return Response.success(taxService.getById(id));
    }

    @Operation(summary = "Tax on an amount (amount * rate / 100)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}/calculate")
    public Response<TaxCalculationDto> calculate(@PathVariable Long id, @RequestParam BigDecimal amount) {
        return Response.success(taxService.calculate(id, amount));
    }

    @Operation(summary = "Create a tax configuration")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<TaxConfigurationResponseDto> create(@Valid @RequestBody TaxConfigurationRequestDto request) {
        return Response.success(taxService.create(request), "Tax configuration created successfully.");
    }

    @Operation(summary = "Update a tax configuration")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PutMapping("/{id}")
    public Response<TaxConfigurationResponseDto> update(@PathVariable Long id, @Valid @RequestBody TaxConfigurationRequestDto request) {
        return Response.success(taxService.update(id, request), "Tax configuration updated successfully.");
    }

    @Operation(summary = "Delete a tax configuration without transactions")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        taxService.delete(id);
        return Response.success("Tax configuration deleted successfully.");
    }
}
