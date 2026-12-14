package com.famari.accounting.service.payable;

import com.famari.accounting.dto.payable.SupplierPaymentRequestDto;
import com.famari.accounting.dto.payable.SupplierPaymentResponseDto;
import com.famari.accounting.enums.payable.SupplierPaymentPaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/** Payments of supplier bills (PHP AccountingController@storeSupplierPayment). */
public interface SupplierPaymentService {

    Page<SupplierPaymentResponseDto> search(String search, Long supplierId, Long billId, SupplierPaymentPaymentMethod method,
                                            LocalDate from, LocalDate to, Pageable pageable);

    SupplierPaymentResponseDto getById(Long id);

    /** Records a payment and updates the bill's paid/outstanding amounts and status. */
    SupplierPaymentResponseDto create(SupplierPaymentRequestDto request);
}
