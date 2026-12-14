package com.famari.finance.service.invoice;

import com.famari.finance.dto.invoice.InvoiceFilterDto;
import com.famari.finance.dto.invoice.InvoicePaymentRequestDto;
import com.famari.finance.dto.invoice.InvoiceRequestDto;
import com.famari.finance.dto.invoice.InvoiceResponseDto;
import com.famari.finance.dto.invoice.InvoiceSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Customer invoices as managed from the finance menu (PHP FinanceController invoice* methods).
 * The tables belong to the accounting module (customer_invoices, invoice_line_items, customer_payments).
 */
public interface FinanceInvoiceService {

    Page<InvoiceResponseDto> search(InvoiceFilterDto filter, Pageable pageable);

    /** Invoice with line items and payments (show, payment form and print views). */
    InvoiceResponseDto getById(Long id);

    InvoiceResponseDto create(InvoiceRequestDto request);

    InvoiceResponseDto update(Long id, InvoiceRequestDto request);

    void delete(Long id);

    InvoiceResponseDto recordPayment(Long id, InvoicePaymentRequestDto request);

    InvoiceSummaryDto summary();
}
