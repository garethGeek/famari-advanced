package com.famari.accounting.entity.payable;

import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.enums.payable.SupplierPaymentPaymentMethod;
import com.famari.common.entity.BaseEntity;
import com.famari.inventory.entity.supplier.Supplier;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "supplier_payments" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "supplier_payments",
    indexes = {
        @Index(name = "supplier_payments_supplier_bill_id_foreign", columnList = "supplier_bill_id"),
        @Index(name = "supplier_payments_supplier_id_payment_date_index", columnList = "supplier_id, payment_date"),
        @Index(name = "supplier_payments_bank_account_id_foreign", columnList = "bank_account_id")
    })
public class SupplierPayment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_bill_id", nullable = false)
    private SupplierBill supplierBill;

    @Column(name = "payment_number", nullable = false, unique = true, length = 255)
    private String paymentNumber;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 50)
    private SupplierPaymentPaymentMethod paymentMethod;

    @Column(name = "reference_number", length = 255)
    private String referenceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id")
    private BankAccount bankAccount;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "exchange_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal exchangeRate = new BigDecimal("1.0000");
}
