package com.famari.finance.dto.income;

import com.famari.finance.dto.related.CustomerSummaryDto;
import com.famari.finance.dto.related.OrderSummaryDto;
import com.famari.finance.dto.related.TripSummaryDto;
import com.famari.finance.enums.income.IncomeCategory;
import com.famari.finance.enums.income.IncomeFrequency;
import com.famari.finance.enums.income.IncomeIncomeType;
import com.famari.finance.enums.income.IncomePaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One income record with its customer, trip and order summaries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeResponseDto {

    private Long id;
    private String incomeNumber;
    private String title;
    private String description;

    private Long customerId;
    private String customerName;
    private CustomerSummaryDto customer;
    private Long tripId;
    private TripSummaryDto trip;
    private Long orderId;
    private OrderSummaryDto order;

    private IncomeCategory category;
    private IncomeIncomeType incomeType;

    private BigDecimal grossAmount;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal netAmount;
    private BigDecimal amountReceived;
    private BigDecimal amountDue;

    private LocalDate incomeDate;
    private LocalDate dueDate;
    private IncomePaymentStatus paymentStatus;
    /** Income::is_overdue: due date passed and not fully received. */
    private boolean overdue;

    private String paymentMethod;
    private String referenceNumber;
    private String invoiceNumber;
    private String currency;
    private BigDecimal exchangeRate;

    private IncomeFrequency frequency;
    private LocalDate nextOccurrence;
    private Boolean isRecurring;
    private Boolean isActive;
    private String notes;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
}
