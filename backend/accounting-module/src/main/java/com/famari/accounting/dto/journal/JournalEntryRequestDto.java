package com.famari.accounting.dto.journal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** New journal entry (PHP AccountingController@storeJournalEntry). Total debits must equal total credits. */
@Data
public class JournalEntryRequestDto {

    @NotNull
    private LocalDate transactionDate;

    /** manual, invoice, payment, expense or adjustment (PHP form options); defaults to manual. */
    @Size(max = 50)
    private String referenceType;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @NotNull
    @Size(min = 2, message = "A journal entry needs at least two lines")
    @Valid
    private List<JournalLineRequestDto> details;
}
