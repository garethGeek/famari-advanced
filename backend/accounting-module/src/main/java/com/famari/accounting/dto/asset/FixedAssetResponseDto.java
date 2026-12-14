package com.famari.accounting.dto.asset;

import com.famari.accounting.enums.asset.FixedAssetCondition;
import com.famari.accounting.enums.asset.FixedAssetDepreciationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FixedAssetResponseDto {

    private Long id;
    private String assetCode;
    private String assetName;
    private String category;
    private String description;
    private LocalDate purchaseDate;
    private BigDecimal purchaseCost;
    private BigDecimal salvageValue;
    private Integer usefulLifeYears;
    private Integer usefulLifeMonths;
    private FixedAssetDepreciationMethod depreciationMethod;
    private BigDecimal currentValue;
    private BigDecimal accumulatedDepreciation;
    /** Purchase cost - accumulated depreciation (PHP net_book_value accessor). */
    private BigDecimal netBookValue;
    /** Next monthly depreciation amount by the asset's method. */
    private BigDecimal monthlyDepreciation;
    /** 100 / useful life in months (PHP depreciation_rate accessor). */
    private BigDecimal depreciationRate;
    private String location;
    private FixedAssetCondition condition;
    private String serialNumber;
    private Long supplierId;
    private String supplierName;
    private Long chartOfAccountId;
    private String chartOfAccountName;
    private Long depreciationAccountId;
    private String depreciationAccountName;
    private Long expenseAccountId;
    private String expenseAccountName;
    private Boolean isActive;
    /** ACTIVE, INACTIVE or DISPOSED (list status column). */
    private String status;
    /** Detail endpoint only. */
    private List<AssetDepreciationResponseDto> depreciations;
    private LocalDateTime createdAt;
}
