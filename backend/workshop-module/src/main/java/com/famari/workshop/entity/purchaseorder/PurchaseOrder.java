package com.famari.workshop.entity.purchaseorder;

import com.famari.common.entity.BaseEntity;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "purchase_orders" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "purchase_orders",
    indexes = {
        @Index(name = "purchase_orders_created_by_foreign", columnList = "created_by_employee_id"),
        @Index(name = "purchase_orders_maintenance_request_id_index", columnList = "maintenance_request_id")
    })
public class PurchaseOrder extends BaseEntity {

    @Column(name = "po_number", nullable = false, unique = true, length = 255)
    private String poNumber;

    /**
     * Employee record of the user who raised the order. Nullable in the port: orders raised by a user
     * without an employee record show "System" (as the PHP views did); PHP hard-coded employee 1.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_employee_id")
    private Employee createdByEmployee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private PurchaseOrderStatus status = PurchaseOrderStatus.PENDING;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = new BigDecimal("0.00");

    @Column(name = "supplier_name", columnDefinition = "TEXT")
    private String supplierName;

    @Column(name = "supplier_contact", columnDefinition = "TEXT")
    private String supplierContact;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "ordered_at")
    private LocalDateTime orderedAt;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    /** Maintenance request the order was raised for (PHP fillable maintenance_request_id; column added in the port). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maintenance_request_id")
    private MaintenanceRequest maintenanceRequest;

    /** Name of the user who approved the order (PHP fillable approved_by; column added in the port). */
    @Column(name = "approved_by", length = 255)
    private String approvedBy;

    /** PHP fillable approved_at; column added in the port. */
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderSparePart> items = new ArrayList<>();
}
