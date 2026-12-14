package com.famari.finance.dto.revenue;

import com.famari.finance.enums.revenue.RevenueCategory;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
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
 * Create / update a revenue record (PHP FinanceController::storeRevenue / updateRevenue rules).
 * Total, amount due and the revenue number are calculated by the server.
 */
@Getter
@Setter
@NoArgsConstructor
public class RevenueRequestDto {

    private Long customerId;
    private Long tripId;
    private Long orderId;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description may not be longer than 255 characters")
    private String description;

    @NotNull(message = "Category is required")
    private RevenueCategory category;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.00", message = "Amount may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Amount must have at most 2 decimal places")
    private BigDecimal amount;

    @DecimalMin(value = "0.00", message = "Tax amount may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Tax amount must have at most 2 decimal places")
    private BigDecimal taxAmount;

    @NotNull(message = "Revenue date is required")
    private LocalDate revenueDate;

    @Size(max = 100, message = "Payment method may not be longer than 100 characters")
    private String paymentMethod;

    @Size(max = 100, message = "Reference number may not be longer than 100 characters")
    private String referenceNumber;

    @Size(max = 3, message = "Currency must be a 3-letter code")
    private String currency;

    @DecimalMin(value = "0.00", message = "Exchange rate may not be negative")
    @Digits(integer = 6, fraction = 4, message = "Exchange rate must have at most 4 decimal places")
    private BigDecimal exchangeRate;

    private String notes;

    /**
     * Update only (PHP edit form): PENDING or OVERDUE is kept while nothing has been received;
     * otherwise the status follows the amounts (Revenue::updatePaymentStatus).
     */
    private RevenuePaymentStatus paymentStatus;

    /** Update only (PHP edit form "Amount Received"). Null keeps the current value. */
    @DecimalMin(value = "0.00", message = "Amount received may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Amount received must have at most 2 decimal places")
    private BigDecimal amountReceived;
}
