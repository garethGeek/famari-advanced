package com.famari.accounting.dto.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Money received this month: customer payments plus other bank deposits/transfers in. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashInflowsDto {

    private BigDecimal customerPayments;
    private BigDecimal otherIncome;
    private BigDecimal total;
}
