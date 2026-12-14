package com.famari.accounting.repository.journal;

import java.math.BigDecimal;

/** Total debits and credits posted to one account. */
public interface AccountMovementView {

    Long getAccountId();

    BigDecimal getDebit();

    BigDecimal getCredit();
}
