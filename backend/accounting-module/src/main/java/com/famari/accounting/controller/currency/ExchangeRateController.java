package com.famari.accounting.controller.currency;

import com.famari.accounting.dto.currency.ExchangeRateRequestDto;
import com.famari.accounting.dto.currency.ExchangeRateResponseDto;
import com.famari.accounting.service.currency.ExchangeRateService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Exchange rates (PHP AccountingController@exchangeRates, @updateExchangeRates; routes accounting.currency.rates*).
 */
@Tag(name = "Accounting - Currencies")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/exchange-rates")
public class ExchangeRateController {

    private final ExchangeRateService rateService;

    @Operation(summary = "Search exchange rates (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<ExchangeRateResponseDto> list(
            @RequestParam(required = false) Long currencyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "rateDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(rateService.search(currencyId, from, to, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Latest rate of every currency")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/latest")
    public ListResponse<ExchangeRateResponseDto> latest() {
        return ListResponse.success(rateService.latest());
    }

    @Operation(summary = "Save the rates of one date (existing rows of that date are updated)")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListResponse<ExchangeRateResponseDto> save(@Valid @RequestBody ExchangeRateRequestDto request) {
        return ListResponse.success(rateService.save(request), "Exchange rates updated successfully.");
    }

    @Operation(summary = "Delete an exchange rate")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        rateService.delete(id);
        return Response.success("Exchange rate deleted successfully.");
    }
}
