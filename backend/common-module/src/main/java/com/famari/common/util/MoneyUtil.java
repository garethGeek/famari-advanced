package com.famari.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Null-safe BigDecimal arithmetic, rounded to 2 decimal places (money).
 */
public final class MoneyUtil {

    private MoneyUtil() {
    }

    public static final int SCALE = 2;

    public static BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public static BigDecimal round(BigDecimal value) {
        return zeroIfNull(value).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal add(BigDecimal a, BigDecimal b) {
        return round(zeroIfNull(a).add(zeroIfNull(b)));
    }

    public static BigDecimal subtract(BigDecimal a, BigDecimal b) {
        return round(zeroIfNull(a).subtract(zeroIfNull(b)));
    }

    public static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return round(zeroIfNull(a).multiply(zeroIfNull(b)));
    }

    public static BigDecimal multiply(BigDecimal a, long quantity) {
        return round(zeroIfNull(a).multiply(BigDecimal.valueOf(quantity)));
    }

    /** a / b, or zero when b is zero/null. */
    public static BigDecimal divide(BigDecimal a, BigDecimal b) {
        if (b == null || b.signum() == 0) {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        }
        return zeroIfNull(a).divide(b, SCALE, RoundingMode.HALF_UP);
    }

    /** value * percent / 100. */
    public static BigDecimal percentOf(BigDecimal value, BigDecimal percent) {
        return round(zeroIfNull(value).multiply(zeroIfNull(percent)).divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
    }

    /** part / whole * 100, or zero when whole is zero. */
    public static BigDecimal percentage(BigDecimal part, BigDecimal whole) {
        if (whole == null || whole.signum() == 0) {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        }
        return zeroIfNull(part).multiply(BigDecimal.valueOf(100)).divide(whole, SCALE, RoundingMode.HALF_UP);
    }
}
