package com.famari.accounting.dto.receivable;

import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerInvoiceResponseDto {

    private Long id;
    private String invoiceNumber;
    private Long customerId;
    private String customerName;
    private Long tripId;
    private Long orderId;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal amountDue;
    private CustomerInvoiceStatus status;
    private LocalDate paidDate;
    private String paymentTerms;
    private String notes;
    private String currency;
    private BigDecimal exchangeRate;
    private Long chartOfAccountId;
    private String chartOfAccountName;
    /** Days past the due date (0 when not yet due or settled). */
    private long daysOverdue;
    private boolean overdue;
    /** current, 1-30, 31-60, 61-90 or 90+ (PHP CustomerInvoice::getAgingCategoryAttribute). */
    private String agingCategory;
    /** Detail endpoint only. */
    private List<InvoiceLineResponseDto> lineItems;
    /** Detail endpoint only. */
    private List<CustomerPaymentResponseDto> payments;
    private LocalDateTime createdAt;
}
