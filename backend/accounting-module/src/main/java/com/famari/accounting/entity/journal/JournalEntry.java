package com.famari.accounting.entity.journal;

import com.famari.accounting.enums.journal.JournalEntryStatus;
import com.famari.common.entity.BaseEntity;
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
 * Table "journal_entries" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "journal_entries",
    indexes = {
        @Index(name = "journal_entries_created_by_foreign", columnList = "created_by_user_id"),
        @Index(name = "journal_entries_approved_by_foreign", columnList = "approved_by"),
        @Index(name = "journal_entries_reversed_by_foreign", columnList = "reversed_by"),
        @Index(name = "journal_entries_status_transaction_date_index", columnList = "status, transaction_date"),
        @Index(name = "journal_entries_reference_type_reference_id_index", columnList = "reference_type, reference_id")
    })
public class JournalEntry extends BaseEntity {

    @Column(name = "journal_number", nullable = false, unique = true, length = 255)
    private String journalNumber;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "reference_type", length = 255)
    private String referenceType;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "total_debit", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalDebit;

    @Column(name = "total_credit", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalCredit;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private JournalEntryStatus status = JournalEntryStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdByUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversed_by")
    private User reversedBy;

    @Column(name = "reversed_at")
    private LocalDateTime reversedAt;

    @Column(name = "reversal_reason", length = 255)
    private String reversalReason;

    @OneToMany(mappedBy = "journalEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JournalEntryDetail> details = new ArrayList<>();
}
