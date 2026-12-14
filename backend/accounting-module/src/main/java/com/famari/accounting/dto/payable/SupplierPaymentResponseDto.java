package com.famari.accounting.dto.payable;

import com.famari.accounting.enums.payable.SupplierPaymentPaymentMethod;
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
public class SupplierPaymentResponseDto {

    private Long id;
    private String paymentNumber;
    private Long supplierId;
    private String supplierName;
    private Long supplierBillId;
    private String billNumber;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private SupplierPaymentPaymentMethod paymentMethod;
    private String referenceNumber;
    private Long bankAccountId;
    private String bankAccountName;
    private String notes;
    private String currency;
    private BigDecimal exchangeRate;
    private LocalDateTime createdAt;
}
