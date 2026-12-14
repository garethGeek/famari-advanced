package com.famari.finance.dto.invoice;

import com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payment received on an invoice (PHP FinanceController::recordInvoicePayment). Saved as a customer_payments row.
 */
@Getter
@Setter
@NoArgsConstructor
public class InvoicePaymentRequestDto {

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Payment amount must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Payment amount must have at most 2 decimal places")
    private BigDecimal paymentAmount;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    /** customer_payments.payment_method: CASH, BANK_TRANSFER, CHEQUE, CARD, MOBILE_MONEY. */
    @NotNull(message = "Payment method is required")
    private CustomerPaymentPaymentMethod paymentMethod;

    @Size(max = 100, message = "Reference number may not be longer than 100 characters")
    private String referenceNumber;

    private String notes;
}
