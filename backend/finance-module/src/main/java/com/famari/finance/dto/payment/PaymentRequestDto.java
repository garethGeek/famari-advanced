package com.famari.finance.dto.payment;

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
 * Payment received against an income or revenue record
 * (PHP FinanceController::recordIncomePayment / recordRevenuePayment).
 */
@Getter
@Setter
@NoArgsConstructor
public class PaymentRequestDto {

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Payment amount must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Payment amount must have at most 2 decimal places")
    private BigDecimal paymentAmount;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    @NotBlank(message = "Payment method is required")
    @Size(max = 100, message = "Payment method may not be longer than 100 characters")
    private String paymentMethod;

    @Size(max = 100, message = "Reference number may not be longer than 100 characters")
    private String referenceNumber;

    private String notes;
}
