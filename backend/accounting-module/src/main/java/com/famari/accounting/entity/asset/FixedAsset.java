package com.famari.accounting.entity.asset;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.enums.asset.FixedAssetCondition;
import com.famari.accounting.enums.asset.FixedAssetDepreciationMethod;
import com.famari.common.entity.BaseEntity;
import com.famari.inventory.entity.supplier.Supplier;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "fixed_assets" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fixed_assets",
    indexes = {
        @Index(name = "fixed_assets_supplier_id_foreign", columnList = "supplier_id"),
        @Index(name = "fixed_assets_chart_of_account_id_foreign", columnList = "chart_of_account_id"),
        @Index(name = "fixed_assets_depreciation_account_id_foreign", columnList = "depreciation_account_id"),
        @Index(name = "fixed_assets_expense_account_id_foreign", columnList = "expense_account_id")
    })
public class FixedAsset extends BaseEntity {

    @Column(name = "asset_name", nullable = false, length = 255)
    private String assetName;

    @Column(name = "asset_code", nullable = false, unique = true, length = 255)
    private String assetCode;

    @Column(name = "category", nullable = false, length = 255)
    private String category;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "purchase_cost", nullable = false, precision = 15, scale = 2)
    private BigDecimal purchaseCost;

    @Column(name = "salvage_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal salvageValue = new BigDecimal("0.00");

    @Column(name = "useful_life_years", nullable = false)
    private Integer usefulLifeYears = 0;

    @Column(name = "useful_life_months", nullable = false)
    private Integer usefulLifeMonths = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "depreciation_method", nullable = false, length = 50)
    private FixedAssetDepreciationMethod depreciationMethod = FixedAssetDepreciationMethod.STRAIGHT_LINE;

    @Column(name = "current_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal currentValue = new BigDecimal("0.00");

    @Column(name = "accumulated_depreciation", nullable = false, precision = 15, scale = 2)
    private BigDecimal accumulatedDepreciation = new BigDecimal("0.00");

    @Column(name = "location", length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition", nullable = false, length = 50)
    private FixedAssetCondition condition = FixedAssetCondition.GOOD;

    @Column(name = "serial_number", length = 255)
    private String serialNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chart_of_account_id", nullable = false)
    private ChartOfAccount chartOfAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depreciation_account_id", nullable = false)
    private ChartOfAccount depreciationAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_account_id", nullable = false)
    private ChartOfAccount expenseAccount;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "fixedAsset")
    private List<AssetDepreciation> depreciations = new ArrayList<>();
}
