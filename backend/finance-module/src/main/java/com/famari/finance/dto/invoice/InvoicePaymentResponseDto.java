package com.famari.finance.dto.invoice;

import com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A payment recorded against an invoice (customer_payments row).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoicePaymentResponseDto {

    private Long id;
    private String paymentNumber;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private CustomerPaymentPaymentMethod paymentMethod;
    private String referenceNumber;
    private String notes;
    private String currency;
    private String createdBy;
    private LocalDateTime createdAt;
}
