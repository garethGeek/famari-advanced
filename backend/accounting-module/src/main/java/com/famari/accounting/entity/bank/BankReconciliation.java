package com.famari.accounting.entity.bank;

import com.famari.accounting.enums.bank.BankReconciliationStatus;
import com.famari.common.entity.BaseEntity;
import com.famari.uaa.entity.user.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "bank_reconciliations" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bank_reconciliations",
    indexes = {
        @Index(name = "bank_reconciliations_bank_account_id_foreign", columnList = "bank_account_id"),
        @Index(name = "bank_reconciliations_reconciled_by_foreign", columnList = "reconciled_by")
    })
public class BankReconciliation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private BankAccount bankAccount;

    @Column(name = "reconciliation_date", nullable = false)
    private LocalDate reconciliationDate;

    @Column(name = "statement_ending_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal statementEndingBalance;

    @Column(name = "book_ending_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal bookEndingBalance;

    @Column(name = "difference", nullable = false, precision = 15, scale = 2)
    private BigDecimal difference = new BigDecimal("0.00");

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private BankReconciliationStatus status = BankReconciliationStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reconciled_by")
    private User reconciledBy;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
