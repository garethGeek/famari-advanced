package com.famari.accounting.repository.asset;

import java.math.BigDecimal;

/** Register totals for the fixed-asset summary cards. */
public interface FixedAssetTotalsView {

    BigDecimal getTotalCost();

    BigDecimal getTotalDepreciation();

    BigDecimal getTotalCurrentValue();

    Long getTotalAssets();
}
