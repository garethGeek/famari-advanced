package com.famari.accounting.service.bank;

import com.famari.accounting.dto.bank.BankReconciliationRequestDto;
import com.famari.accounting.dto.bank.BankReconciliationResponseDto;
import com.famari.accounting.enums.bank.BankReconciliationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Bank reconciliations (PHP AccountingController@bankReconciliation; BankReconciliation model). */
public interface BankReconciliationService {

    Page<BankReconciliationResponseDto> search(Long bankAccountId, BankReconciliationStatus status, Pageable pageable);

    BankReconciliationResponseDto getById(Long id);

    /** Draft reconciliation: book balance at the date vs the statement balance. */
    BankReconciliationResponseDto create(BankReconciliationRequestDto request);

    /** Completes a draft whose difference is zero and marks the transactions up to the date as reconciled. */
    BankReconciliationResponseDto complete(Long id);

    void delete(Long id);
}
