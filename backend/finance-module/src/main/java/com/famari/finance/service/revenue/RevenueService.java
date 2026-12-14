package com.famari.finance.service.revenue;

import com.famari.finance.dto.payment.PaymentRequestDto;
import com.famari.finance.dto.revenue.RevenueFilterDto;
import com.famari.finance.dto.revenue.RevenueRequestDto;
import com.famari.finance.dto.revenue.RevenueResponseDto;
import com.famari.finance.dto.revenue.RevenueSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Revenue management (PHP FinanceController revenue* methods and the Revenue model).
 */
public interface RevenueService {

    Page<RevenueResponseDto> search(RevenueFilterDto filter, Pageable pageable);

    RevenueResponseDto getById(Long id);

    RevenueResponseDto create(RevenueRequestDto request);

    RevenueResponseDto update(Long id, RevenueRequestDto request);

    void delete(Long id);

    RevenueResponseDto recordPayment(Long id, PaymentRequestDto request);

    RevenueSummaryDto summary();
}
