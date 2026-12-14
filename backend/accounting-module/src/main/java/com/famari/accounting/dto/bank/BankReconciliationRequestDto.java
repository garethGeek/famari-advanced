package com.famari.accounting.dto.bank;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Start a reconciliation: the book balance at the date is computed and compared with the statement. */
@Data
public class BankReconciliationRequestDto {

    @NotNull
    private Long bankAccountId;

    @NotNull
    private LocalDate reconciliationDate;

    @NotNull
    @Digits(integer = 13, fraction = 2)
    private BigDecimal statementEndingBalance;

    @Size(max = 2000)
    private String notes;
}
