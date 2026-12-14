package com.famari.accounting.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** PHP AccountingController@cashFlow: movements of the cash accounts (chart accounts linked to bank accounts). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashFlowDto {

    private LocalDate fromDate;
    private LocalDate toDate;
    private List<CashFlowAccountDto> accounts;
    private BigDecimal openingBalance;
    private BigDecimal totalInflows;
    private BigDecimal totalOutflows;
    private BigDecimal netChange;
    private BigDecimal closingBalance;
}
