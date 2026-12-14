package com.famari.accounting.dto.receivable;

import com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPaymentResponseDto {

    private Long id;
    private String paymentNumber;
    private Long customerId;
    private String customerName;
    private Long customerInvoiceId;
    private String invoiceNumber;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private CustomerPaymentPaymentMethod paymentMethod;
    private String referenceNumber;
    private Long bankAccountId;
    private String bankAccountName;
    private String notes;
    private String currency;
    private BigDecimal exchangeRate;
    private LocalDateTime createdAt;
}
