package com.famari.accounting.service.journal;

import com.famari.accounting.entity.account.ChartOfAccount;

import java.math.BigDecimal;

/** One line of a system-generated journal entry (exactly one of debit/credit is positive). */
public record PostingLine(ChartOfAccount account, BigDecimal debit, BigDecimal credit, String description) {

    public static PostingLine debit(ChartOfAccount account, BigDecimal amount, String description) {
        return new PostingLine(account, amount, BigDecimal.ZERO, description);
    }

    public static PostingLine credit(ChartOfAccount account, BigDecimal amount, String description) {
        return new PostingLine(account, BigDecimal.ZERO, amount, description);
    }
}
