package com.famari.finance.dto.income;

import com.famari.finance.enums.income.IncomeCategory;
import com.famari.finance.enums.income.IncomeFrequency;
import com.famari.finance.enums.income.IncomeIncomeType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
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
 * Create / update an income record (PHP FinanceController::storeIncome / updateIncome rules).
 * Net amount, amount due, income number and next occurrence are calculated by the server.
 */
@Getter
@Setter
@NoArgsConstructor
public class IncomeRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title may not be longer than 255 characters")
    private String title;

    private String description;

    /** customers.id (optional). */
    private Long customerId;

    /** trips.id (optional). */
    private Long tripId;

    /** orders.id (optional). */
    private Long orderId;

    @NotNull(message = "Category is required")
    private IncomeCategory category;

    @NotNull(message = "Income type is required")
    private IncomeIncomeType incomeType;

    @NotNull(message = "Gross amount is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Gross amount must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Gross amount must have at most 2 decimal places")
    private BigDecimal grossAmount;

    @DecimalMin(value = "0.00", message = "Tax amount may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Tax amount must have at most 2 decimal places")
    private BigDecimal taxAmount;

    @DecimalMin(value = "0.00", message = "Discount amount may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Discount amount must have at most 2 decimal places")
    private BigDecimal discountAmount;

    @NotNull(message = "Income date is required")
    private LocalDate incomeDate;

    private LocalDate dueDate;

    @Size(max = 100, message = "Payment method may not be longer than 100 characters")
    private String paymentMethod;

    @Size(max = 100, message = "Reference number may not be longer than 100 characters")
    private String referenceNumber;

    @Size(max = 100, message = "Invoice number may not be longer than 100 characters")
    private String invoiceNumber;

    @Size(max = 3, message = "Currency must be a 3-letter code")
    private String currency;

    @DecimalMin(value = "0.00", message = "Exchange rate may not be negative")
    @Digits(integer = 6, fraction = 4, message = "Exchange rate must have at most 4 decimal places")
    private BigDecimal exchangeRate;

    /** Ignored (forced to ONE_TIME) when isRecurring is false. */
    private IncomeFrequency frequency;

    private Boolean isRecurring = false;

    private String notes;

    @JsonIgnore
    @AssertTrue(message = "The due date must be a date after or equal to the income date")
    public boolean isDueDateOnOrAfterIncomeDate() {
        return dueDate == null || incomeDate == null || !dueDate.isBefore(incomeDate);
    }

    @JsonIgnore
    @AssertTrue(message = "Please select a valid frequency for recurring income")
    public boolean isFrequencyValidForRecurring() {
        return !Boolean.TRUE.equals(isRecurring) || (frequency != null && frequency != IncomeFrequency.ONE_TIME);
    }
}
