package com.famari.accounting.repository.account;

import com.famari.accounting.enums.account.ChartOfAccountAccountType;

import java.math.BigDecimal;

/** Sum of current balances and number of accounts for one account type. */
public interface AccountTypeTotalView {

    ChartOfAccountAccountType getAccountType();

    BigDecimal getTotal();

    Long getAccountCount();
}
