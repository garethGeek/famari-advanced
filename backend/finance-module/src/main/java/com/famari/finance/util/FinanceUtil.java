package com.famari.finance.util;

import com.famari.common.constants.AppConstants;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.StringUtil;
import java.math.BigDecimal;
import java.util.Locale;

/**
 * Small helpers shared by the finance services.
 */
public final class FinanceUtil {

    private FinanceUtil() {
    }

    /** Upper-case 3-letter currency, TZS when empty (PHP: $data['currency'] ?? 'TZS'). */
    public static String currencyOrDefault(String currency) {
        return StringUtil.isBlank(currency) ? AppConstants.DEFAULT_CURRENCY : currency.trim().toUpperCase(Locale.ROOT);
    }

    /** Exchange rate, 1 when empty (PHP: $data['exchange_rate'] ?? 1). */
    public static BigDecimal exchangeRateOrDefault(BigDecimal rate) {
        return rate != null ? rate : BigDecimal.ONE;
    }

    /** Rounded value, or 0.00 when negative. */
    public static BigDecimal notNegative(BigDecimal value) {
        BigDecimal rounded = MoneyUtil.round(value);
        return rounded.signum() < 0 ? MoneyUtil.round(BigDecimal.ZERO) : rounded;
    }

    public static BigDecimal zero() {
        return MoneyUtil.round(BigDecimal.ZERO);
    }
}
