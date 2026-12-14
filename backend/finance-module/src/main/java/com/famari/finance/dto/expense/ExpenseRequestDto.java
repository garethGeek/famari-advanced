package com.famari.finance.dto.expense;

import com.famari.finance.enums.expense.ExpensePaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Create / update an expense (PHP FinanceController::storeExpense / updateExpense rules).
 */
@Getter
@Setter
@NoArgsConstructor
public class ExpenseRequestDto {

    /** fuel, maintenance, insurance, registration, tolls, parking, office, utilities, salaries, other. */
    @NotBlank(message = "Category is required")
    @Size(max = 255, message = "Category may not be longer than 255 characters")
    private String category;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.00", message = "Amount may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Amount may have at most 8 digits and 2 decimal places")
    private BigDecimal amount;

    @NotNull(message = "Expense date is required")
    private LocalDate expenseDate;

    /** vehicles.id (optional; empty = general expense). */
    private Long vehicleId;

    @Size(max = 255, message = "Receipt number may not be longer than 255 characters")
    private String receiptNumber;

    @Size(max = 255, message = "Vendor may not be longer than 255 characters")
    private String vendor;

    private ExpensePaymentMethod paymentMethod;
}
