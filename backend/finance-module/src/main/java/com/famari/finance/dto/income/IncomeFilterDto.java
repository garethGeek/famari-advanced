package com.famari.finance.dto.income;

import com.famari.finance.enums.income.IncomeCategory;
import com.famari.finance.enums.income.IncomeIncomeType;
import com.famari.finance.enums.income.IncomePaymentStatus;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filters of the income list (search box, category, status, type, customer, date range).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeFilterDto {

    private String search;
    private IncomeCategory category;
    /** OVERDUE also matches pending records whose due date has passed (Income::scopeOverdue). */
    private IncomePaymentStatus status;
    private IncomeIncomeType incomeType;
    private Long customerId;
    private Boolean isRecurring;
    private LocalDate dateFrom;
    private LocalDate dateTo;
}
