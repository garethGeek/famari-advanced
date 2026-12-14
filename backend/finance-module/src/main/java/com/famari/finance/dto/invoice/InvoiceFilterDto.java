package com.famari.finance.dto.invoice;

import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filters of the invoice list.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceFilterDto {

    private String search;
    /** OVERDUE also matches pending/partial invoices past their due date. */
    private CustomerInvoiceStatus status;
    private Long customerId;
    private LocalDate dateFrom;
    private LocalDate dateTo;
}
