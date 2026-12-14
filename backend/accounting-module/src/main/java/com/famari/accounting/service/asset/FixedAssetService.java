package com.famari.accounting.service.asset;

import com.famari.accounting.dto.asset.AssetDepreciationResponseDto;
import com.famari.accounting.dto.asset.DepreciationRequestDto;
import com.famari.accounting.dto.asset.FixedAssetRequestDto;
import com.famari.accounting.dto.asset.FixedAssetResponseDto;
import com.famari.accounting.dto.asset.FixedAssetSummaryDto;
import com.famari.accounting.enums.asset.FixedAssetCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/** Fixed assets and depreciation (PHP AccountingController@fixedAssets ... @calculateDepreciation; FixedAsset model). */
public interface FixedAssetService {

    Page<FixedAssetResponseDto> search(String search, String category, Boolean isActive, FixedAssetCondition condition, Pageable pageable);

    FixedAssetSummaryDto summary();

    List<String> categories();

    /** Asset with its depreciation history. */
    FixedAssetResponseDto getById(Long id);

    FixedAssetResponseDto create(FixedAssetRequestDto request);

    FixedAssetResponseDto update(Long id, FixedAssetRequestDto request);

    void delete(Long id);

    Page<AssetDepreciationResponseDto> depreciations(Long assetId, LocalDate from, LocalDate to, Pageable pageable);

    /** Records one month of depreciation and posts Dr expense / Cr accumulated depreciation. */
    AssetDepreciationResponseDto recordDepreciation(DepreciationRequestDto request);
}
