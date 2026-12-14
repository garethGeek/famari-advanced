package com.famari.accounting.repository.payable;

import java.math.BigDecimal;

/** Open supplier bill totals for the accounts-payable cards. */
public interface PayableTotalsView {

    BigDecimal getTotalOutstanding();

    Long getBillCount();

    BigDecimal getOverdueAmount();

    Long getOverdueCount();

    BigDecimal getDueThisWeekAmount();

    Long getDueThisWeekCount();
}
