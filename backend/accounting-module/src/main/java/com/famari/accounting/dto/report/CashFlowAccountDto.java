package com.famari.accounting.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashFlowAccountDto {

    private Long accountId;
    private String accountCode;
    private String accountName;
    private BigDecimal openingBalance;
    private BigDecimal inflows;
    private BigDecimal outflows;
    private BigDecimal netChange;
    private BigDecimal closingBalance;
}
