package com.famari.accounting.dto.payable;

import com.famari.accounting.enums.payable.SupplierPaymentPaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Payment of a supplier bill (PHP AccountingController@storeSupplierPayment). */
@Data
public class SupplierPaymentRequestDto {

    @NotNull
    private Long supplierBillId;

    @NotNull
    @DecimalMin(value = "0.01", message = "must be greater than zero")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal amount;

    @NotNull
    private LocalDate paymentDate;

    @NotNull
    private SupplierPaymentPaymentMethod paymentMethod;

    private Long bankAccountId;

    @Size(max = 255)
    private String referenceNumber;

    @Size(max = 2000)
    private String notes;
}
