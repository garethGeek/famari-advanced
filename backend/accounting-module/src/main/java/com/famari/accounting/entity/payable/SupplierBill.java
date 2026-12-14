package com.famari.accounting.entity.payable;

import com.famari.accounting.enums.payable.SupplierBillStatus;
import com.famari.common.entity.BaseEntity;
import com.famari.inventory.entity.supplier.Supplier;
import com.famari.uaa.entity.user.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "supplier_bills" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "supplier_bills",
    indexes = {
        @Index(name = "supplier_bills_created_by_foreign", columnList = "created_by_user_id"),
        @Index(name = "supplier_bills_approved_by_foreign", columnList = "approved_by"),
        @Index(name = "supplier_bills_status_due_date_index", columnList = "status, due_date"),
        @Index(name = "supplier_bills_supplier_id_index", columnList = "supplier_id")
    })
public class SupplierBill extends BaseEntity {

    @Column(name = "bill_number", nullable = false, unique = true, length = 255)
    private String billNumber;

    @Column(name = "supplier_invoice_number", nullable = false, length = 255)
    private String supplierInvoiceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "bill_date", nullable = false)
    private LocalDate billDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "subtotal", nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxAmount = new BigDecimal("0.00");

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal paidAmount = new BigDecimal("0.00");

    @Column(name = "outstanding_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal outstandingAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private SupplierBillStatus status = SupplierBillStatus.DRAFT;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "purchase_order_number", length = 255)
    private String purchaseOrderNumber;

    @Column(name = "line_items", nullable = false, columnDefinition = "TEXT")
    private String lineItems;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdByUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @OneToMany(mappedBy = "supplierBill", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillLineItem> billLineItems = new ArrayList<>();

    @OneToMany(mappedBy = "supplierBill")
    private List<SupplierPayment> payments = new ArrayList<>();
}
