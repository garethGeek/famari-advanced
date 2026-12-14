package com.famari.finance.entity.income;

import com.famari.common.entity.BaseEntity;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.entity.order.CustomerOrder;
import com.famari.finance.enums.income.IncomeCategory;
import com.famari.finance.enums.income.IncomeFrequency;
import com.famari.finance.enums.income.IncomeIncomeType;
import com.famari.finance.enums.income.IncomePaymentStatus;
import com.famari.trip.entity.trip.Trip;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "income" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "income",
    indexes = {
        @Index(name = "income_trip_id_foreign", columnList = "trip_id"),
        @Index(name = "income_order_id_foreign", columnList = "order_id"),
        @Index(name = "income_income_date_payment_status_index", columnList = "income_date, payment_status"),
        @Index(name = "income_category_income_type_index", columnList = "category, income_type"),
        @Index(name = "income_customer_id_income_date_index", columnList = "customer_id, income_date")
    })
public class Income extends BaseEntity {

    @Column(name = "income_number", nullable = false, unique = true, length = 255)
    private String incomeNumber;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private CustomerOrder order;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private IncomeCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "income_type", nullable = false, length = 50)
    private IncomeIncomeType incomeType;

    @Column(name = "gross_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxAmount = new BigDecimal("0.00");

    @Column(name = "discount_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal discountAmount = new BigDecimal("0.00");

    @Column(name = "net_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "income_date", nullable = false)
    private LocalDate incomeDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 50)
    private IncomePaymentStatus paymentStatus = IncomePaymentStatus.PENDING;

    @Column(name = "amount_received", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountReceived = new BigDecimal("0.00");

    @Column(name = "amount_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountDue;

    @Column(name = "payment_method", length = 255)
    private String paymentMethod;

    @Column(name = "reference_number", length = 255)
    private String referenceNumber;

    @Column(name = "invoice_number", length = 255)
    private String invoiceNumber;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "TZS";

    @Column(name = "exchange_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal exchangeRate = new BigDecimal("1.0000");

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 50)
    private IncomeFrequency frequency = IncomeFrequency.ONE_TIME;

    @Column(name = "next_occurrence")
    private LocalDate nextOccurrence;

    @Column(name = "is_recurring", nullable = false)
    private Boolean isRecurring = false;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;
}
