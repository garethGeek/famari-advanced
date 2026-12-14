package com.famari.finance.service.income;

import com.famari.finance.dto.income.IncomeFilterDto;
import com.famari.finance.dto.income.IncomeRequestDto;
import com.famari.finance.dto.income.IncomeResponseDto;
import com.famari.finance.dto.income.IncomeSummaryDto;
import com.famari.finance.dto.payment.PaymentRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Income management (PHP FinanceController income* methods and the Income model).
 */
public interface IncomeService {

    Page<IncomeResponseDto> search(IncomeFilterDto filter, Pageable pageable);

    IncomeResponseDto getById(Long id);

    IncomeResponseDto create(IncomeRequestDto request);

    IncomeResponseDto update(Long id, IncomeRequestDto request);

    void delete(Long id);

    /** Income::markAsReceived. */
    IncomeResponseDto recordPayment(Long id, PaymentRequestDto request);

    /** Income::createNextOccurrence: copies a recurring income to its next date. Returns the new record. */
    IncomeResponseDto createNextOccurrence(Long id);

    IncomeSummaryDto summary();
}
