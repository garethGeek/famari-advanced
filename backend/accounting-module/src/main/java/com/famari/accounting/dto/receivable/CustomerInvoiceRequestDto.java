package com.famari.accounting.dto.receivable;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** New customer invoice (PHP AccountingController@storeInvoice). The due date must be after the invoice date. */
@Data
public class CustomerInvoiceRequestDto {

    @NotNull
    private Long customerId;

    @NotNull
    private LocalDate invoiceDate;

    @NotNull
    private LocalDate dueDate;

    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal taxAmount;

    @Size(max = 255)
    private String paymentTerms;

    @Size(max = 2000)
    private String notes;

    @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter currency code")
    private String currency;

    @DecimalMin(value = "0.0001")
    @Digits(integer = 6, fraction = 4)
    private BigDecimal exchangeRate;

    /** Accounts-receivable account (optional). */
    private Long chartOfAccountId;

    @NotEmpty
    @Valid
    private List<InvoiceLineRequestDto> lineItems;
}
