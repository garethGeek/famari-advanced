package com.famari.accounting.service.receivable;

import com.famari.accounting.dto.receivable.CustomerInvoiceRequestDto;
import com.famari.accounting.dto.receivable.CustomerInvoiceResponseDto;
import com.famari.accounting.dto.receivable.ReceivableSummaryDto;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/** Customer invoices (PHP AccountingController@accountsReceivable, @storeInvoice). */
public interface CustomerInvoiceService {

    /**
     * @param outstandingOnly only open invoices (not paid or cancelled), as on the PHP AR index
     */
    Page<CustomerInvoiceResponseDto> search(String search, CustomerInvoiceStatus status, Long customerId,
                                            boolean outstandingOnly, LocalDate from, LocalDate to, Pageable pageable);

    /** Aging cards of the AR index. */
    ReceivableSummaryDto summary();

    CustomerInvoiceResponseDto getById(Long id);

    CustomerInvoiceResponseDto create(CustomerInvoiceRequestDto request);
}
