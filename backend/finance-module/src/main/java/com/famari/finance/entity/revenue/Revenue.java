package com.famari.finance.entity.revenue;

import com.famari.common.entity.BaseEntity;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.entity.order.CustomerOrder;
import com.famari.finance.enums.revenue.RevenueCategory;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
import com.famari.trip.entity.trip.Trip;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "revenues" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "revenues",
    indexes = {
        @Index(name = "revenues_customer_id_foreign", columnList = "customer_id"),
        @Index(name = "revenues_trip_id_foreign", columnList = "trip_id"),
        @Index(name = "revenues_order_id_foreign", columnList = "order_id")
    })
public class Revenue extends BaseEntity {

    @Column(name = "revenue_number", nullable = false, unique = true, length = 255)
    private String revenueNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private CustomerOrder order;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private RevenueCategory category;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxAmount = new BigDecimal("0.00");

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "revenue_date", nullable = false)
    private LocalDate revenueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 50)
    private RevenuePaymentStatus paymentStatus = RevenuePaymentStatus.PENDING;

    @Column(name = "amount_received", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountReceived = new BigDecimal("0.00");

    @Column(name = "amount_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountDue;

    @Column(name = "payment_method", length = 255)
    private String paymentMethod;

    @Column(name = "reference_number", length = 255)
    private String referenceNumber;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "TZS";

    @Column(name = "exchange_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal exchangeRate = new BigDecimal("1.0000");

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
