package com.famari.accounting.dto.journal;

import com.famari.accounting.enums.journal.JournalEntryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JournalEntryResponseDto {

    private Long id;
    private String journalNumber;
    private LocalDate transactionDate;
    private String referenceType;
    private Long referenceId;
    private String description;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private JournalEntryStatus status;
    private Long createdById;
    private String createdByName;
    private Long approvedById;
    private String approvedByName;
    private LocalDateTime approvedAt;
    private Long reversedById;
    private String reversedByName;
    private LocalDateTime reversedAt;
    private String reversalReason;
    /** Lines (detail endpoint only). */
    private List<JournalLineResponseDto> details;
    private LocalDateTime createdAt;
}
