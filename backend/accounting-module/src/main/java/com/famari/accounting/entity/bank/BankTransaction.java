package com.famari.accounting.entity.bank;

import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "bank_transactions" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bank_transactions",
    indexes = {
        @Index(name = "bank_transactions_journal_entry_id_foreign", columnList = "journal_entry_id"),
        @Index(name = "bank_transactions_bank_account_id_transaction_date_index", columnList = "bank_account_id, transaction_date"),
        @Index(name = "bank_transactions_is_reconciled_index", columnList = "is_reconciled")
    })
public class BankTransaction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private BankAccount bankAccount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 50)
    private BankTransactionTransactionType transactionType;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "reference_number", length = 255)
    private String referenceNumber;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "payee_payer", length = 255)
    private String payeePayer;

    @Column(name = "is_reconciled", nullable = false)
    private Boolean isReconciled = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id")
    private JournalEntry journalEntry;
}
