package com.famari.finance.dto.invoice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Create / update a customer invoice from the finance screens (PHP FinanceController::storeInvoice / updateInvoice).
 * Subtotal (sum of the lines), total and amount due are calculated by the server.
 */
@Getter
@Setter
@NoArgsConstructor
public class InvoiceRequestDto {

    @NotNull(message = "Customer is required")
    private Long customerId;

    private Long tripId;

    private Long orderId;

    @NotNull(message = "Invoice date is required")
    private LocalDate invoiceDate;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    @DecimalMin(value = "0.00", message = "Tax amount may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Tax amount must have at most 2 decimal places")
    private BigDecimal taxAmount;

    @DecimalMin(value = "0.00", message = "Discount amount may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Discount amount must have at most 2 decimal places")
    private BigDecimal discountAmount;

    /** net_15, net_30, net_60, due_on_receipt, cash_on_delivery. */
    @Size(max = 100, message = "Payment terms may not be longer than 100 characters")
    private String paymentTerms;

    @Size(max = 3, message = "Currency must be a 3-letter code")
    private String currency;

    @DecimalMin(value = "0.00", message = "Exchange rate may not be negative")
    @Digits(integer = 6, fraction = 4, message = "Exchange rate must have at most 4 decimal places")
    private BigDecimal exchangeRate;

    private String notes;

    @NotEmpty(message = "At least one line item is required")
    @Valid
    private List<InvoiceLineItemRequestDto> lineItems = new ArrayList<>();

    @JsonIgnore
    @AssertTrue(message = "The due date must be a date after the invoice date")
    public boolean isDueDateAfterInvoiceDate() {
        return dueDate == null || invoiceDate == null || dueDate.isAfter(invoiceDate);
    }
}
