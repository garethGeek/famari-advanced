package com.famari.accounting.dto.journal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** Reverse a posted journal entry (journal_entries.reversed_by / reversed_at / reversal_reason). */
@Data
public class JournalReverseRequestDto {

    @NotBlank
    @Size(max = 255)
    private String reason;

    /** Date of the reversing entry; defaults to today. */
    private LocalDate reversalDate;
}
