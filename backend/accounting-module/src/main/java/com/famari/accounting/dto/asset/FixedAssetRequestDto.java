package com.famari.accounting.dto.asset;

import com.famari.accounting.enums.asset.FixedAssetCondition;
import com.famari.accounting.enums.asset.FixedAssetDepreciationMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Create/update a fixed asset (PHP AccountingController@storeFixedAsset / updateFixedAsset rules). */
@Data
public class FixedAssetRequestDto {

    @NotBlank
    @Size(max = 255)
    private String assetCode;

    @NotBlank
    @Size(max = 255)
    private String assetName;

    @NotBlank
    @Size(max = 255)
    private String category;

    @Size(max = 2000)
    private String description;

    @NotNull
    private LocalDate purchaseDate;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal purchaseCost;

    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal salvageValue;

    @NotNull
    @Min(1)
    @Max(100)
    private Integer usefulLifeYears;

    @Min(0)
    @Max(11)
    private Integer usefulLifeMonths;

    @NotNull
    private FixedAssetDepreciationMethod depreciationMethod;

    @Size(max = 255)
    private String location;

    private FixedAssetCondition condition;

    @Size(max = 255)
    private String serialNumber;

    private Long supplierId;

    /** Asset (cost) account. */
    @NotNull
    private Long chartOfAccountId;

    /** Accumulated depreciation account. */
    @NotNull
    private Long depreciationAccountId;

    /** Depreciation expense account. */
    @NotNull
    private Long expenseAccountId;

    private Boolean isActive;
}
