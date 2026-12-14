package com.famari.finance.entity.cashreceipt;

import com.famari.accounting.entity.bank.BankAccount;
import com.famari.common.entity.BaseEntity;
import com.famari.finance.enums.cashreceipt.CashReceiptPaymentMethod;
import com.famari.finance.enums.cashreceipt.CashReceiptStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "cash_receipts" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cash_receipts",
    indexes = {
        @Index(name = "cash_receipts_bank_account_id_foreign", columnList = "bank_account_id"),
        @Index(name = "cash_receipts_receipt_date_index", columnList = "receipt_date"),
        @Index(name = "cash_receipts_payment_method_index", columnList = "payment_method"),
        @Index(name = "cash_receipts_status_index", columnList = "status")
    })
public class CashReceipt extends BaseEntity {

    @Column(name = "receipt_number", nullable = false, unique = true, length = 255)
    private String receiptNumber;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @Column(name = "received_from", nullable = false, length = 255)
    private String receivedFrom;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 50)
    private CashReceiptPaymentMethod paymentMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id")
    private BankAccount bankAccount;

    @Column(name = "reference_number", length = 255)
    private String referenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private CashReceiptStatus status = CashReceiptStatus.PENDING;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}
