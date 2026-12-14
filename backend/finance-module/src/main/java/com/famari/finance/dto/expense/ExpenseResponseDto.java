package com.famari.finance.dto.expense;

import com.famari.finance.dto.related.VehicleSummaryDto;
import com.famari.finance.enums.expense.ExpensePaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One expense with its vehicle summary.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseResponseDto {

    private Long id;
    private String category;
    /** Expense::category_display ("office" -> "Office Supplies"). */
    private String categoryLabel;
    private String description;
    private BigDecimal amount;
    private LocalDate expenseDate;

    private Long vehicleId;
    private String vehicleLabel;
    private VehicleSummaryDto vehicle;

    private String receiptNumber;
    private String vendor;
    private ExpensePaymentMethod paymentMethod;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
}
