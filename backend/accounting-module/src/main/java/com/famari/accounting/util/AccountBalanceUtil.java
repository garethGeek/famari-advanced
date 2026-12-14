package com.famari.accounting.util;

import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.common.util.MoneyUtil;

import java.math.BigDecimal;

/**
 * Normal-balance rules (PHP ChartOfAccount::updateBalance): assets and expenses increase with
 * debits; liabilities, equity and revenue increase with credits.
 */
public final class AccountBalanceUtil {

    private AccountBalanceUtil() {
    }

    public static boolean isDebitNormal(ChartOfAccountAccountType type) {
        return type == ChartOfAccountAccountType.ASSET || type == ChartOfAccountAccountType.EXPENSE;
    }

    /** Change of the account balance caused by the given debit and credit amounts. */
    public static BigDecimal balanceEffect(ChartOfAccountAccountType type, BigDecimal debit, BigDecimal credit) {
        return isDebitNormal(type) ? MoneyUtil.subtract(debit, credit) : MoneyUtil.subtract(credit, debit);
    }

    /** Debit column of a trial balance for an account with this balance (PHP trial-balance view rules). */
    public static BigDecimal debitColumn(ChartOfAccountAccountType type, BigDecimal balance) {
        BigDecimal b = MoneyUtil.round(balance);
        if (isDebitNormal(type)) {
            return b.signum() >= 0 ? b : BigDecimal.ZERO.setScale(MoneyUtil.SCALE);
        }
        return b.signum() < 0 ? b.abs() : BigDecimal.ZERO.setScale(MoneyUtil.SCALE);
    }

    /** Credit column of a trial balance for an account with this balance. */
    public static BigDecimal creditColumn(ChartOfAccountAccountType type, BigDecimal balance) {
        BigDecimal b = MoneyUtil.round(balance);
        if (isDebitNormal(type)) {
            return b.signum() < 0 ? b.abs() : BigDecimal.ZERO.setScale(MoneyUtil.SCALE);
        }
        return b.signum() >= 0 ? b : BigDecimal.ZERO.setScale(MoneyUtil.SCALE);
    }
}
