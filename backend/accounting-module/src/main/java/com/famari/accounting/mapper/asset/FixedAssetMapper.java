package com.famari.accounting.mapper.asset;

import com.famari.accounting.dto.asset.AssetDepreciationResponseDto;
import com.famari.accounting.dto.asset.FixedAssetResponseDto;
import com.famari.accounting.entity.asset.AssetDepreciation;
import com.famari.accounting.entity.asset.FixedAsset;
import com.famari.accounting.enums.asset.FixedAssetCondition;
import com.famari.accounting.mapper.account.ChartOfAccountMapper;
import com.famari.accounting.util.DepreciationCalculator;
import com.famari.inventory.entity.supplier.Supplier;
import org.springframework.stereotype.Component;

import java.util.List;

/** FixedAsset / AssetDepreciation -> DTOs. Call inside a transaction. */
@Component
public class FixedAssetMapper {

    /** List row (supplier and accounts must be fetched; no depreciation history). */
    public FixedAssetResponseDto toListDto(FixedAsset a) {
        Supplier supplier = a.getSupplier();
        return FixedAssetResponseDto.builder()
                .id(a.getId())
                .assetCode(a.getAssetCode())
                .assetName(a.getAssetName())
                .category(a.getCategory())
                .description(a.getDescription())
                .purchaseDate(a.getPurchaseDate())
                .purchaseCost(a.getPurchaseCost())
                .salvageValue(a.getSalvageValue())
                .usefulLifeYears(a.getUsefulLifeYears())
                .usefulLifeMonths(a.getUsefulLifeMonths())
                .depreciationMethod(a.getDepreciationMethod())
                .currentValue(a.getCurrentValue())
                .accumulatedDepreciation(a.getAccumulatedDepreciation())
                .netBookValue(DepreciationCalculator.netBookValue(a))
                .depreciationRate(DepreciationCalculator.depreciationRate(a))
                .location(a.getLocation())
                .condition(a.getCondition())
                .serialNumber(a.getSerialNumber())
                .supplierId(supplier == null ? null : supplier.getId())
                .supplierName(supplier == null ? null : supplier.getName())
                .chartOfAccountId(a.getChartOfAccount() == null ? null : a.getChartOfAccount().getId())
                .chartOfAccountName(ChartOfAccountMapper.fullName(a.getChartOfAccount()))
                .depreciationAccountId(a.getDepreciationAccount() == null ? null : a.getDepreciationAccount().getId())
                .depreciationAccountName(ChartOfAccountMapper.fullName(a.getDepreciationAccount()))
                .expenseAccountId(a.getExpenseAccount() == null ? null : a.getExpenseAccount().getId())
                .expenseAccountName(ChartOfAccountMapper.fullName(a.getExpenseAccount()))
                .isActive(a.getIsActive())
                .status(status(a))
                .createdAt(a.getCreatedAt())
                .build();
    }

    /** Full asset with depreciation history and next monthly depreciation. */
    public FixedAssetResponseDto toDto(FixedAsset a, List<AssetDepreciation> depreciations) {
        FixedAssetResponseDto dto = toListDto(a);
        dto.setMonthlyDepreciation(DepreciationCalculator.monthlyAmount(a, depreciations.size()));
        dto.setDepreciations(depreciations.stream().map(d -> toDepreciationDto(d, a)).toList());
        return dto;
    }

    public AssetDepreciationResponseDto toDepreciationDto(AssetDepreciation d, FixedAsset asset) {
        return AssetDepreciationResponseDto.builder()
                .id(d.getId())
                .fixedAssetId(asset.getId())
                .assetCode(asset.getAssetCode())
                .assetName(asset.getAssetName())
                .depreciationDate(d.getDepreciationDate())
                .depreciationAmount(d.getDepreciationAmount())
                .accumulatedDepreciation(d.getAccumulatedDepreciation())
                .netBookValue(d.getNetBookValue())
                .journalEntryId(d.getJournalEntry() == null ? null : d.getJournalEntry().getId())
                .journalNumber(d.getJournalEntry() == null ? null : d.getJournalEntry().getJournalNumber())
                .notes(d.getNotes())
                .createdAt(d.getCreatedAt())
                .build();
    }

    /** List status column: DISPOSED (condition), INACTIVE (is_active false) or ACTIVE. */
    public static String status(FixedAsset a) {
        if (a.getCondition() == FixedAssetCondition.DISPOSED) {
            return "DISPOSED";
        }
        return Boolean.TRUE.equals(a.getIsActive()) ? "ACTIVE" : "INACTIVE";
    }
}
