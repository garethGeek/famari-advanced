package com.famari.accounting.repository.receivable;

import java.math.BigDecimal;

/** Outstanding customer invoice amounts by days overdue (PHP AR index and aging report buckets). */
public interface ReceivableAgingView {

    BigDecimal getTotalOutstanding();

    /** Not overdue or at most 30 days overdue. */
    BigDecimal getCurrentAmount();

    BigDecimal getDays31To60();

    BigDecimal getDays61To90();

    BigDecimal getOver90();

    Long getInvoiceCount();
}
