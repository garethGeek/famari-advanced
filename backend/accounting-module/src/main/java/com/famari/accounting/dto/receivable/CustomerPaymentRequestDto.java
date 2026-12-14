package com.famari.accounting.dto.receivable;

import com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Payment against a customer invoice (PHP AccountingController@storePayment). */
@Data
public class CustomerPaymentRequestDto {

    @NotNull
    private Long customerInvoiceId;

    @NotNull
    @DecimalMin(value = "0.01", message = "must be greater than zero")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal amount;

    @NotNull
    private LocalDate paymentDate;

    @NotNull
    private CustomerPaymentPaymentMethod paymentMethod;

    private Long bankAccountId;

    @Size(max = 255)
    private String referenceNumber;

    @Size(max = 2000)
    private String notes;
}
