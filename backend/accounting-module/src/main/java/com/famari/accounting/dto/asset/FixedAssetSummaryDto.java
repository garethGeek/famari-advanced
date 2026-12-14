package com.famari.accounting.dto.asset;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** PHP fixedAssets(): total cost, accumulated depreciation, net book value and number of assets. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FixedAssetSummaryDto {

    private BigDecimal totalCost;
    private BigDecimal totalDepreciation;
    private BigDecimal netBookValue;
    private BigDecimal totalCurrentValue;
    private long totalAssets;
}
