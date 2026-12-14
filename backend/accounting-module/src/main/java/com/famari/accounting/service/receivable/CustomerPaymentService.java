package com.famari.accounting.service.receivable;

import com.famari.accounting.dto.receivable.CustomerPaymentRequestDto;
import com.famari.accounting.dto.receivable.CustomerPaymentResponseDto;
import com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/** Customer payments against invoices (PHP AccountingController@storePayment). */
public interface CustomerPaymentService {

    Page<CustomerPaymentResponseDto> search(String search, Long customerId, Long invoiceId, CustomerPaymentPaymentMethod method,
                                            LocalDate from, LocalDate to, Pageable pageable);

    CustomerPaymentResponseDto getById(Long id);

    /** Records a payment and updates the invoice's paid/due amounts and status. */
    CustomerPaymentResponseDto create(CustomerPaymentRequestDto request);
}
