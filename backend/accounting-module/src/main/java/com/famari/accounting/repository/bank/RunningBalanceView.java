package com.famari.accounting.repository.bank;

import java.math.BigDecimal;

/** Cumulative signed amount of a bank account's transactions up to and including one transaction. */
public interface RunningBalanceView {

    Long getId();

    BigDecimal getRunning();
}
