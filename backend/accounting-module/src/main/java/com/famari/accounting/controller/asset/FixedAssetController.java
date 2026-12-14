package com.famari.accounting.controller.asset;

import com.famari.accounting.dto.asset.AssetDepreciationResponseDto;
import com.famari.accounting.dto.asset.DepreciationRequestDto;
import com.famari.accounting.dto.asset.FixedAssetRequestDto;
import com.famari.accounting.dto.asset.FixedAssetResponseDto;
import com.famari.accounting.dto.asset.FixedAssetSummaryDto;
import com.famari.accounting.enums.asset.FixedAssetCondition;
import com.famari.accounting.service.asset.FixedAssetService;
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
 * Fixed assets and depreciation (PHP AccountingController@fixedAssets ... @calculateDepreciation;
 * routes accounting.fixed-assets.*).
 */
@Tag(name = "Accounting - Fixed Assets")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/accounting/fixed-assets")
public class FixedAssetController {

    private final FixedAssetService assetService;

    @Operation(summary = "Search fixed assets (paged, by asset code by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping
    public PageResponse<FixedAssetResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) FixedAssetCondition condition,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "assetCode") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(assetService.search(search, category, isActive, condition, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Cost, depreciation and net book value totals (fixed assets cards)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/summary")
    public Response<FixedAssetSummaryDto> summary() {
        return Response.success(assetService.summary());
    }

    @Operation(summary = "Asset categories in use")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/categories")
    public ListResponse<String> categories() {
        return ListResponse.success(assetService.categories());
    }

    @Operation(summary = "Depreciation history (paged, newest first by default)")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/depreciations")
    public PageResponse<AssetDepreciationResponseDto> depreciations(
            @RequestParam(required = false) Long assetId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "depreciationDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(assetService.depreciations(assetId, from, to, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Record one month of depreciation and post it to the ledger")
    @RequiredPermission(PermissionCode.ACCOUNTING_POST_JOURNAL)
    @PostMapping("/depreciation/calculate")
    @ResponseStatus(HttpStatus.CREATED)
    public Response<AssetDepreciationResponseDto> calculateDepreciation(@Valid @RequestBody DepreciationRequestDto request) {
        return Response.success(assetService.recordDepreciation(request), "Depreciation calculated and recorded successfully.");
    }

    @Operation(summary = "One asset with its depreciation history")
    @RequiredPermission(PermissionCode.ACCOUNTING_VIEW)
    @GetMapping("/{id}")
    public Response<FixedAssetResponseDto> get(@PathVariable Long id) {
        return Response.success(assetService.getById(id));
    }

    @Operation(summary = "Create a fixed asset")
    @RequiredPermission(PermissionCode.ACCOUNTING_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<FixedAssetResponseDto> create(@Valid @RequestBody FixedAssetRequestDto request) {
        return Response.success(assetService.create(request), "Fixed asset created successfully.");
    }

    @Operation(summary = "Update a fixed asset")
    @RequiredPermission(PermissionCode.ACCOUNTING_EDIT)
    @PutMapping("/{id}")
    public Response<FixedAssetResponseDto> update(@PathVariable Long id, @Valid @RequestBody FixedAssetRequestDto request) {
        return Response.success(assetService.update(id, request), "Fixed asset updated successfully.");
    }

    @Operation(summary = "Delete a fixed asset and its depreciation rows (posted journals stay)")
    @RequiredPermission(PermissionCode.ACCOUNTING_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        assetService.delete(id);
        return Response.success("Fixed asset deleted successfully.");
    }
}
