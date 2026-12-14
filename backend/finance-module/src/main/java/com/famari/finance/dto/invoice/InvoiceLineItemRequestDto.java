package com.famari.finance.dto.invoice;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One invoice line (PHP rules line_items.*.description / quantity / unit_price). The line total is calculated.
 */
@Getter
@Setter
@NoArgsConstructor
public class InvoiceLineItemRequestDto {

    @NotBlank(message = "Line item description is required")
    private String description;

    @NotNull(message = "Line item quantity is required")
    @DecimalMin(value = "0.00", message = "Line item quantity may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Line item quantity may have at most 8 digits and 2 decimal places")
    private BigDecimal quantity;

    @NotNull(message = "Line item unit price is required")
    @DecimalMin(value = "0.00", message = "Line item unit price may not be negative")
    @Digits(integer = 13, fraction = 2, message = "Line item unit price must have at most 2 decimal places")
    private BigDecimal unitPrice;
}
