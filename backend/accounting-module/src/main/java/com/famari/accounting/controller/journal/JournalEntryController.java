package com.famari.accounting.controller.journal;

import com.famari.accounting.dto.journal.JournalEntryRequestDto;
import com.famari.accounting.dto.journal.JournalEntryResponseDto;
import com.famari.accounting.dto.journal.JournalEntryStatsDto;
import com.famari.accounting.dto.journal.JournalReverseRequestDto;
import com.famari.accounting.enums.journal.JournalEntryStatus;
import com.famari.accounting.service.journal.JournalEntryService;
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
 * Journal entries (PHP AccountingController@journalEntries, @createJournalEntry, @storeJournalEntry,
 * @postJournalEntry; routes accounting.journal-entries.*). Posted entries are reversed, never edited.
 */
@Tag(name = "Accounting - Journal Entries")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/journal-entries")
public class JournalEntryController {

    private final JournalEntryService journalService;

    @Operation(summary = "Search journal entries (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<JournalEntryResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) JournalEntryStatus status,
            @RequestParam(required = false) String referenceType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "transactionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(journalService.search(search, status, referenceType, from, to,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Entry counts by status (journal index cards)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/stats")
    public Response<JournalEntryStatsDto> stats() {
        return Response.success(journalService.stats());
    }

    @Operation(summary = "One journal entry with its lines")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<JournalEntryResponseDto> get(@PathVariable Long id) {
        return Response.success(journalService.getById(id));
    }

    @Operation(summary = "Create a balanced draft journal entry")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<JournalEntryResponseDto> create(@Valid @RequestBody JournalEntryRequestDto request) {
        return Response.success(journalService.create(request), "Journal entry created successfully.");
    }

    @Operation(summary = "Post a draft entry to the ledger (debits must equal credits)")
    @RequiredPermission(PermissionCode.ACCOUNTING_POST_JOURNAL)
    @PostMapping("/{id}/post")
    public Response<JournalEntryResponseDto> post(@PathVariable Long id) {
        return Response.success(journalService.post(id), "Journal entry posted successfully.");
    }

    @Operation(summary = "Reverse a posted entry by posting the opposite entry")
    @RequiredPermission(PermissionCode.ACCOUNTING_POST_JOURNAL)
    @PostMapping("/{id}/reverse")
    public Response<JournalEntryResponseDto> reverse(@PathVariable Long id, @Valid @RequestBody JournalReverseRequestDto request) {
        return Response.success(journalService.reverse(id, request), "Journal entry reversed successfully.");
    }

    @Operation(summary = "Delete a draft entry")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        journalService.delete(id);
        return Response.success("Journal entry deleted successfully.");
    }
}
