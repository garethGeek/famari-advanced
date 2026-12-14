package com.famari.accounting.dto.receivable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** PHP accounts-receivable cards: total outstanding, current (0-30 days), 31-60 days, over 60 days. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReceivableSummaryDto {

    private BigDecimal totalOutstanding;
    private BigDecimal currentAmount;
    private BigDecimal days31To60;
    private BigDecimal days61To90;
    private BigDecimal over90;
    private BigDecimal over60;
    private long invoiceCount;
}
