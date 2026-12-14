package com.famari.accounting.entity.receivable;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.common.entity.BaseEntity;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.entity.order.CustomerOrder;
import com.famari.trip.entity.trip.Trip;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "customer_invoices" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "customer_invoices",
    indexes = {
        @Index(name = "customer_invoices_trip_id_foreign", columnList = "trip_id"),
        @Index(name = "customer_invoices_order_id_foreign", columnList = "order_id"),
        @Index(name = "customer_invoices_chart_of_account_id_foreign", columnList = "chart_of_account_id"),
        @Index(name = "customer_invoices_customer_id_status_index", columnList = "customer_id, status"),
        @Index(name = "customer_invoices_due_date_status_index", columnList = "due_date, status")
    })
public class CustomerInvoice extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private CustomerOrder order;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 255)
    private String invoiceNumber;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "subtotal", nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal = new BigDecimal("0.00");

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxAmount = new BigDecimal("0.00");

    @Column(name = "discount_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal discountAmount = new BigDecimal("0.00");

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount = new BigDecimal("0.00");

    @Column(name = "amount_paid", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountPaid = new BigDecimal("0.00");

    @Column(name = "amount_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountDue = new BigDecimal("0.00");

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private CustomerInvoiceStatus status = CustomerInvoiceStatus.DRAFT;

    @Column(name = "paid_date")
    private LocalDate paidDate;

    @Column(name = "payment_terms", length = 255)
    private String paymentTerms;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "exchange_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal exchangeRate = new BigDecimal("1.0000");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chart_of_account_id")
    private ChartOfAccount chartOfAccount;

    @OneToMany(mappedBy = "customerInvoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceLineItem> lineItems = new ArrayList<>();

    @OneToMany(mappedBy = "customerInvoice")
    private List<CustomerPayment> payments = new ArrayList<>();
}
