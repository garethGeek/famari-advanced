package com.famari.finance.dto.invoice;

import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.finance.dto.related.CustomerSummaryDto;
import com.famari.finance.dto.related.OrderSummaryDto;
import com.famari.finance.dto.related.TripSummaryDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Customer invoice as shown by the finance screens. lineItems and payments are filled on the detail endpoint only.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponseDto {

    private Long id;
    private String invoiceNumber;

    private Long customerId;
    private String customerName;
    private CustomerSummaryDto customer;
    private Long tripId;
    private TripSummaryDto trip;
    private Long orderId;
    private OrderSummaryDto order;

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

    /** CustomerInvoice::is_overdue: past the due date and not paid. */
    private boolean overdue;
    private long daysOverdue;
    /** CustomerInvoice::aging_category: current, 1-30, 31-60, 61-90, 90+. */
    private String agingCategory;

    private List<InvoiceLineItemResponseDto> lineItems;
    private List<InvoicePaymentResponseDto> payments;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
}
