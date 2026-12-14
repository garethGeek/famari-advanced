package com.famari.accounting.controller.bank;

import com.famari.accounting.dto.bank.BankTransactionRequestDto;
import com.famari.accounting.dto.bank.BankTransactionResponseDto;
import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import com.famari.accounting.service.bank.BankTransactionService;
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
 * Bank transactions (PHP AccountingController@bankTransactions, @storeBankTransaction; route accounting.bank-cash.store-transaction).
 */
@Tag(name = "Accounting - Bank & Cash")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/bank-transactions")
public class BankTransactionController {

    private final BankTransactionService transactionService;

    @Operation(summary = "Search bank transactions with running balance (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<BankTransactionResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long bankAccountId,
            @RequestParam(required = false) BankTransactionTransactionType transactionType,
            @RequestParam(required = false) Boolean isReconciled,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "transactionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(transactionService.search(search, bankAccountId, transactionType, isReconciled, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "One bank transaction")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<BankTransactionResponseDto> get(@PathVariable Long id) {
        return Response.success(transactionService.getById(id));
    }

    @Operation(summary = "Record a deposit or withdrawal (optional contra account posts the journal entry)")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<BankTransactionResponseDto> create(@Valid @RequestBody BankTransactionRequestDto request) {
        return Response.success(transactionService.create(request), "Bank transaction created successfully.");
    }
}
