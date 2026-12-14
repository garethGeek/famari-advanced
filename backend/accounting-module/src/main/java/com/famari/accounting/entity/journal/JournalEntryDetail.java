package com.famari.accounting.entity.journal;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "journal_entry_details" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "journal_entry_details",
    indexes = {
        @Index(name = "journal_entry_details_account_id_foreign", columnList = "account_id"),
        @Index(name = "journal_entry_details_journal_entry_id_account_id_index", columnList = "journal_entry_id, account_id")
    })
public class JournalEntryDetail extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", nullable = false)
    private JournalEntry journalEntry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private ChartOfAccount account;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "debit_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal debitAmount = new BigDecimal("0.00");

    @Column(name = "credit_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal creditAmount = new BigDecimal("0.00");

    @Column(name = "tax_code", length = 255)
    private String taxCode;

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxAmount = new BigDecimal("0.00");
}
