package com.famari.accounting.mapper.journal;

import com.famari.accounting.dto.journal.JournalEntryResponseDto;
import com.famari.accounting.dto.journal.JournalLineResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.entity.journal.JournalEntryDetail;
import com.famari.uaa.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.Comparator;

/**
 * JournalEntry -> DTOs. Call inside a transaction.
 */
@Component
public class JournalEntryMapper {

    /** List row: created-by name, no lines (approvedBy/reversedBy names are left out to avoid extra queries). */
    public JournalEntryResponseDto toListDto(JournalEntry e) {
        return base(e).build();
    }

    /** Full entry with lines and approver/reverser names. */
    public JournalEntryResponseDto toDto(JournalEntry e) {
        return base(e)
                .approvedByName(name(e.getApprovedBy()))
                .reversedByName(name(e.getReversedBy()))
                .details(e.getDetails().stream()
                        .sorted(Comparator.comparing(JournalEntryDetail::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(this::toLineDto)
                        .toList())
                .build();
    }

    public JournalLineResponseDto toLineDto(JournalEntryDetail d) {
        ChartOfAccount a = d.getAccount();
        return JournalLineResponseDto.builder()
                .id(d.getId())
                .accountId(a.getId())
                .accountCode(a.getAccountCode())
                .accountName(a.getAccountName())
                .accountType(a.getAccountType())
                .description(d.getDescription())
                .debitAmount(d.getDebitAmount())
                .creditAmount(d.getCreditAmount())
                .build();
    }

    private JournalEntryResponseDto.JournalEntryResponseDtoBuilder base(JournalEntry e) {
        return JournalEntryResponseDto.builder()
                .id(e.getId())
                .journalNumber(e.getJournalNumber())
                .transactionDate(e.getTransactionDate())
                .referenceType(e.getReferenceType())
                .referenceId(e.getReferenceId())
                .description(e.getDescription())
                .totalDebit(e.getTotalDebit())
                .totalCredit(e.getTotalCredit())
                .status(e.getStatus())
                .createdById(id(e.getCreatedByUser()))
                .createdByName(name(e.getCreatedByUser()))
                .approvedById(id(e.getApprovedBy()))
                .approvedAt(e.getApprovedAt())
                .reversedById(id(e.getReversedBy()))
                .reversedAt(e.getReversedAt())
                .reversalReason(e.getReversalReason())
                .createdAt(e.getCreatedAt());
    }

    private static Long id(User u) {
        return u == null ? null : u.getId();
    }

    private static String name(User u) {
        return u == null ? null : u.getName();
    }
}
