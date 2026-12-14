package com.famari.accounting.dto.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** PHP AccountingController@bankCashManagement (bank-cash/index view). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankCashOverviewDto {

    private List<BankAccountResponseDto> bankAccounts;
    private BigDecimal totalBalance;
    private List<BankTransactionResponseDto> recentTransactions;
    private LocalDate monthStart;
    private LocalDate monthEnd;
    private CashInflowsDto monthlyInflows;
    private CashOutflowsDto monthlyOutflows;
}
