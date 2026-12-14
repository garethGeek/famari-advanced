package com.famari.finance.service.expense;

import com.famari.finance.dto.expense.ExpenseFilterDto;
import com.famari.finance.dto.expense.ExpenseRequestDto;
import com.famari.finance.dto.expense.ExpenseResponseDto;
import com.famari.finance.dto.expense.ExpenseSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Expense management (PHP FinanceController expense* methods).
 */
public interface ExpenseService {

    Page<ExpenseResponseDto> search(ExpenseFilterDto filter, Pageable pageable);

    ExpenseResponseDto getById(Long id);

    ExpenseResponseDto create(ExpenseRequestDto request);

    ExpenseResponseDto update(Long id, ExpenseRequestDto request);

    void delete(Long id);

    ExpenseSummaryDto summary();
}
