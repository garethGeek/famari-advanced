package com.famari.accounting.service.payable;

import com.famari.accounting.dto.payable.PayableSummaryDto;
import com.famari.accounting.dto.payable.SupplierBillRequestDto;
import com.famari.accounting.dto.payable.SupplierBillResponseDto;
import com.famari.accounting.enums.payable.SupplierBillStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/** Supplier bills (PHP AccountingController@accountsPayable, @storeBill). */
public interface SupplierBillService {

    /**
     * @param outstandingOnly only open bills (not paid or cancelled), as on the PHP AP index
     * @param overdueOnly     only open bills past their due date (PHP SupplierBill::scopeOverdue)
     */
    Page<SupplierBillResponseDto> search(String search, SupplierBillStatus status, Long supplierId, boolean outstandingOnly,
                                         boolean overdueOnly, LocalDate from, LocalDate to, Pageable pageable);

    /** Cards of the AP index. */
    PayableSummaryDto summary();

    SupplierBillResponseDto getById(Long id);

    SupplierBillResponseDto create(SupplierBillRequestDto request);
}
