package com.famari.accounting.mapper.tax;

import com.famari.accounting.dto.tax.TaxConfigurationResponseDto;
import com.famari.accounting.dto.tax.TaxTransactionResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.tax.TaxConfiguration;
import com.famari.accounting.entity.tax.TaxTransaction;
import com.famari.common.dto.LookupDto;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** TaxConfiguration / TaxTransaction -> DTOs. Call inside a transaction. */
@Component
public class TaxMapper {

    public TaxConfigurationResponseDto toDto(TaxConfiguration t, LocalDate today) {
        ChartOfAccount account = t.getChartOfAccount();
        return TaxConfigurationResponseDto.builder()
                .id(t.getId())
                .taxName(t.getTaxName())
                .taxCode(t.getTaxCode())
                .taxType(t.getTaxType())
                .taxRate(t.getTaxRate())
                .description(t.getDescription())
                .chartOfAccountId(account == null ? null : account.getId())
                .chartOfAccountCode(account == null ? null : account.getAccountCode())
                .chartOfAccountName(account == null ? null : account.getAccountName())
                .isActive(t.getIsActive())
                .effectiveDate(t.getEffectiveDate())
                .endDate(t.getEndDate())
                .effective(isEffective(t, today))
                .createdAt(t.getCreatedAt())
                .build();
    }

    /** "Value Added Tax (18%)" with the tax code. */
    public LookupDto toLookup(TaxConfiguration t) {
        return new LookupDto(t.getId(), t.getTaxName() + " (" + t.getTaxRate().stripTrailingZeros().toPlainString() + "%)", t.getTaxCode());
    }

    public TaxTransactionResponseDto toTransactionDto(TaxTransaction t) {
        TaxConfiguration config = t.getTaxConfiguration();
        return TaxTransactionResponseDto.builder()
                .id(t.getId())
                .taxConfigurationId(config == null ? null : config.getId())
                .taxCode(config == null ? null : config.getTaxCode())
                .taxName(config == null ? null : config.getTaxName())
                .transactionDate(t.getTransactionDate())
                .transactionType(t.getTransactionType())
                .baseAmount(t.getBaseAmount())
                .taxAmount(t.getTaxAmount())
                .referenceNumber(t.getReferenceNumber())
                .description(t.getDescription())
                .sourceDocumentType(t.getSourceDocumentType())
                .sourceDocumentId(t.getSourceDocumentId())
                .journalEntryId(t.getJournalEntry() == null ? null : t.getJournalEntry().getId())
                .journalNumber(t.getJournalEntry() == null ? null : t.getJournalEntry().getJournalNumber())
                .createdAt(t.getCreatedAt())
                .build();
    }

    /** PHP TaxConfiguration::scopeActive. */
    public static boolean isEffective(TaxConfiguration t, LocalDate today) {
        return Boolean.TRUE.equals(t.getIsActive())
                && t.getEffectiveDate() != null && !t.getEffectiveDate().isAfter(today)
                && (t.getEndDate() == null || !t.getEndDate().isBefore(today));
    }
}
