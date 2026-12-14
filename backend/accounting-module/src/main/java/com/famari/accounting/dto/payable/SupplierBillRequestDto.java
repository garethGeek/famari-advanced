package com.famari.accounting.dto.payable;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** New supplier bill (PHP AccountingController@storeBill). The due date must be after the bill date. */
@Data
public class SupplierBillRequestDto {

    @NotNull
    private Long supplierId;

    @NotBlank
    @Size(max = 255)
    private String supplierInvoiceNumber;

    @NotNull
    private LocalDate billDate;

    @NotNull
    private LocalDate dueDate;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @Size(max = 255)
    private String purchaseOrderNumber;

    @DecimalMin("0.00")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal taxAmount;

    @NotEmpty
    @Valid
    private List<BillLineRequestDto> lineItems;
}
