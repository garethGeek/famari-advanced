package com.famari.finance.dto.invoice;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One invoice line.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceLineItemResponseDto {

    private Long id;
    private String description;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    /** quantity x unit price. */
    private BigDecimal totalAmount;
}
