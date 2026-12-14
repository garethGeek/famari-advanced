package com.famari.accounting.util;

import com.famari.accounting.entity.asset.FixedAsset;
import com.famari.accounting.enums.asset.FixedAssetDepreciationMethod;
import com.famari.common.util.MoneyUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Monthly depreciation of a fixed asset.
 * <ul>
 *   <li>STRAIGHT_LINE: (cost - salvage) / useful life in months (PHP FixedAsset::calculateMonthlyDepreciation).</li>
 *   <li>REDUCING_BALANCE: double-declining, net book value * 2 / useful life in months.</li>
 *   <li>SUM_OF_YEARS: (cost - salvage) * remaining years / sum of the years' digits, spread over 12 months.</li>
 * </ul>
 * The amount never takes the net book value below the salvage value, and the last month of the
 * useful life takes whatever is left.
 */
public final class DepreciationCalculator {

    private DepreciationCalculator() {
    }

    public static int totalMonths(FixedAsset asset) {
        int years = asset.getUsefulLifeYears() == null ? 0 : asset.getUsefulLifeYears();
        int months = asset.getUsefulLifeMonths() == null ? 0 : asset.getUsefulLifeMonths();
        return years * 12 + months;
    }

    /** Cost - accumulated depreciation. */
    public static BigDecimal netBookValue(FixedAsset asset) {
        return MoneyUtil.subtract(asset.getPurchaseCost(), asset.getAccumulatedDepreciation());
    }

    /** Amount that can still be depreciated (net book value - salvage value), never negative. */
    public static BigDecimal remainingDepreciable(FixedAsset asset) {
        BigDecimal remaining = MoneyUtil.subtract(netBookValue(asset), asset.getSalvageValue());
        return remaining.signum() < 0 ? BigDecimal.ZERO.setScale(MoneyUtil.SCALE) : remaining;
    }

    /** PHP depreciation_rate accessor: 100 / useful life in months. */
    public static BigDecimal depreciationRate(FixedAsset asset) {
        int months = totalMonths(asset);
        if (months <= 0) {
            return BigDecimal.ZERO.setScale(4);
        }
        return BigDecimal.valueOf(100).divide(BigDecimal.valueOf(months), 4, RoundingMode.HALF_UP);
    }

    /**
     * Depreciation for the next month.
     *
     * @param periodsRecorded number of monthly depreciation entries already recorded for the asset
     */
    public static BigDecimal monthlyAmount(FixedAsset asset, long periodsRecorded) {
        int months = totalMonths(asset);
        BigDecimal remaining = remainingDepreciable(asset);
        if (months <= 0 || remaining.signum() <= 0) {
            return BigDecimal.ZERO.setScale(MoneyUtil.SCALE);
        }
        if (periodsRecorded + 1 >= months) {
            return remaining;
        }
        BigDecimal depreciableBase = MoneyUtil.subtract(asset.getPurchaseCost(), asset.getSalvageValue());
        BigDecimal monthsValue = BigDecimal.valueOf(months);
        FixedAssetDepreciationMethod method = asset.getDepreciationMethod() == null
                ? FixedAssetDepreciationMethod.STRAIGHT_LINE : asset.getDepreciationMethod();
        BigDecimal amount = switch (method) {
            case STRAIGHT_LINE -> depreciableBase.divide(monthsValue, MoneyUtil.SCALE, RoundingMode.HALF_UP);
            case REDUCING_BALANCE -> netBookValue(asset).multiply(BigDecimal.valueOf(2))
                    .divide(monthsValue, MoneyUtil.SCALE, RoundingMode.HALF_UP);
            case SUM_OF_YEARS -> sumOfYearsMonthly(depreciableBase, months, periodsRecorded);
        };
        return MoneyUtil.round(amount.min(remaining));
    }

    private static BigDecimal sumOfYearsMonthly(BigDecimal depreciableBase, int months, long periodsRecorded) {
        int years = (months + 11) / 12;
        long remainingYears = years - periodsRecorded / 12;
        if (remainingYears <= 0) {
            return depreciableBase;
        }
        long sumOfDigits = (long) years * (years + 1) / 2;
        return depreciableBase.multiply(BigDecimal.valueOf(remainingYears))
                .divide(BigDecimal.valueOf(sumOfDigits * 12), MoneyUtil.SCALE, RoundingMode.HALF_UP);
    }
}
