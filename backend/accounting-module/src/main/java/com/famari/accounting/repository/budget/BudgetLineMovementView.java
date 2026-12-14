package com.famari.accounting.repository.budget;

import java.math.BigDecimal;

/** Posted debits/credits on a budget line's account within the budget period. */
public interface BudgetLineMovementView {

    Long getLineId();

    BigDecimal getDebit();

    BigDecimal getCredit();
}
