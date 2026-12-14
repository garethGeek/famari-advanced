package com.famari.accounting.dto.report;

import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialBalanceRowDto {

    private Long accountId;
    private String accountCode;
    private String accountName;
    private ChartOfAccountAccountType accountType;
    private ChartOfAccountAccountSubtype accountSubtype;
    /** Balance in the account's normal direction (opening balance + posted movements up to the date). */
    private BigDecimal balance;
    private BigDecimal debit;
    private BigDecimal credit;
}
