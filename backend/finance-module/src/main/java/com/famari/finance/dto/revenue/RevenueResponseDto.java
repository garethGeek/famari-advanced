package com.famari.finance.dto.revenue;

import com.famari.finance.dto.related.CustomerSummaryDto;
import com.famari.finance.dto.related.OrderSummaryDto;
import com.famari.finance.dto.related.TripSummaryDto;
import com.famari.finance.enums.revenue.RevenueCategory;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One revenue record with its customer, trip and order summaries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueResponseDto {

    private Long id;
    private String revenueNumber;

    private Long customerId;
    private String customerName;
    private CustomerSummaryDto customer;
    private Long tripId;
    private TripSummaryDto trip;
    private Long orderId;
    private OrderSummaryDto order;

    private String description;
    private RevenueCategory category;
    private BigDecimal amount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private LocalDate revenueDate;

    private RevenuePaymentStatus paymentStatus;
    private BigDecimal amountReceived;
    private BigDecimal amountDue;
    /** Revenue::is_overdue: status overdue, or pending for more than 30 days. */
    private boolean overdue;
    /** Revenue::days_overdue: days since the revenue date when overdue, else 0. */
    private long daysOverdue;

    private String paymentMethod;
    private String referenceNumber;
    private String currency;
    private BigDecimal exchangeRate;
    private String notes;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
}
