package com.famari.accounting.entity.asset;

import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "asset_depreciations" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "asset_depreciations",
    indexes = {
        @Index(name = "asset_depreciations_fixed_asset_id_foreign", columnList = "fixed_asset_id"),
        @Index(name = "asset_depreciations_journal_entry_id_foreign", columnList = "journal_entry_id")
    })
public class AssetDepreciation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fixed_asset_id", nullable = false)
    private FixedAsset fixedAsset;

    @Column(name = "depreciation_date", nullable = false)
    private LocalDate depreciationDate;

    @Column(name = "depreciation_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal depreciationAmount;

    @Column(name = "accumulated_depreciation", nullable = false, precision = 15, scale = 2)
    private BigDecimal accumulatedDepreciation;

    @Column(name = "net_book_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal netBookValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id")
    private JournalEntry journalEntry;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
