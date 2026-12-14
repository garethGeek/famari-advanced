package com.famari.finance.dto.expense;

import com.famari.finance.enums.expense.ExpensePaymentMethod;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filters of the expense list.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseFilterDto {

    private String search;
    private String category;
    private Long vehicleId;
    private ExpensePaymentMethod paymentMethod;
    private LocalDate dateFrom;
    private LocalDate dateTo;
}
