package com.famari.finance.service.cashreceipt;

import com.famari.finance.dto.cashreceipt.CashReceiptFilterDto;
import com.famari.finance.dto.cashreceipt.CashReceiptRequestDto;
import com.famari.finance.dto.cashreceipt.CashReceiptResponseDto;
import com.famari.finance.dto.cashreceipt.CashReceiptSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Cash receipts (PHP CashReceiptController, model App\Models\CashReceipt on table cash_receipts).
 */
public interface CashReceiptService {

    Page<CashReceiptResponseDto> search(CashReceiptFilterDto filter, Pageable pageable);

    CashReceiptResponseDto getById(Long id);

    CashReceiptResponseDto create(CashReceiptRequestDto request);

    CashReceiptResponseDto update(Long id, CashReceiptRequestDto request);

    void delete(Long id);

    CashReceiptSummaryDto summary();
}
