package com.famari.accounting.dto.report;

import com.famari.accounting.dto.receivable.CustomerInvoiceResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** PHP AccountingController@agingReport: open invoices and their aging buckets. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgedReceivablesDto {

    private LocalDate asOfDate;
    private BigDecimal current;
    private BigDecimal days31To60;
    private BigDecimal days61To90;
    private BigDecimal over90;
    private BigDecimal total;
    private List<CustomerInvoiceResponseDto> invoices;
}
