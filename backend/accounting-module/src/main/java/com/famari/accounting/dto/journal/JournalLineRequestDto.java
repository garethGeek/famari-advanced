package com.famari.accounting.dto.journal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/** One debit or credit line of a journal entry. */
@Data
public class JournalLineRequestDto {

    @NotNull
    private Long accountId;

    @DecimalMin(value = "0.00", message = "must not be negative")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal debitAmount;

    @DecimalMin(value = "0.00", message = "must not be negative")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal creditAmount;

    @Size(max = 2000)
    private String description;
}
