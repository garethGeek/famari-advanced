package com.famari.accounting.dto.budget;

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
public class BudgetLineResponseDto {

    private Long id;
    private Long accountId;
    private String accountCode;
    private String accountName;
    private ChartOfAccountAccountType accountType;
    private BigDecimal budgetedAmount;
    /** Posted movement on the account within the budget period (in the account's normal direction). */
    private BigDecimal actualAmount;
    /** actual - budgeted (PHP varianceAnalysis). */
    private BigDecimal variance;
    private BigDecimal variancePercentage;
    private String notes;
}
