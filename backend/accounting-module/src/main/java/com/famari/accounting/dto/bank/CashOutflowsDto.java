package com.famari.accounting.dto.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Money paid out this month: supplier payments plus bank withdrawals/transfers out. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashOutflowsDto {

    private BigDecimal supplierPayments;
    private BigDecimal operatingExpenses;
    private BigDecimal total;
}
