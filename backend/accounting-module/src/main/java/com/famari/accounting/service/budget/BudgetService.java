package com.famari.accounting.service.budget;

import com.famari.accounting.dto.budget.BudgetRequestDto;
import com.famari.accounting.dto.budget.BudgetResponseDto;
import com.famari.accounting.dto.budget.BudgetSummaryDto;
import com.famari.accounting.enums.budget.BudgetStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/** Budgets (PHP AccountingController@budgetingManagement ... @varianceAnalysis; Budget model). */
public interface BudgetService {

    Page<BudgetResponseDto> search(String search, BudgetStatus status, LocalDate from, LocalDate to, Pageable pageable);

    BudgetSummaryDto summary();

    /** Budget with lines, actuals and variance. */
    BudgetResponseDto getById(Long id);

    BudgetResponseDto create(BudgetRequestDto request);

    BudgetResponseDto update(Long id, BudgetRequestDto request);

    void delete(Long id);

    /** Every budget with line actuals (posted movements within the budget dates) and variance. */
    List<BudgetResponseDto> varianceAnalysis(BudgetStatus status);
}
