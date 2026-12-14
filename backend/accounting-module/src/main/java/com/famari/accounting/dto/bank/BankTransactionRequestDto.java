package com.famari.accounting.dto.bank;

import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Bank deposit or withdrawal (PHP AccountingController@storeBankTransaction). */
@Data
public class BankTransactionRequestDto {

    @NotNull
    private Long bankAccountId;

    /** DEPOSIT or WITHDRAWAL (PHP rule in:deposit,withdrawal). */
    @NotNull
    private BankTransactionTransactionType transactionType;

    @NotNull
    @DecimalMin(value = "0.01", message = "must be greater than zero")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal amount;

    @NotNull
    private LocalDate transactionDate;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @Size(max = 255)
    private String referenceNumber;

    @Size(max = 255)
    private String payeePayer;

    /**
     * Optional other side of the entry (income, expense, receivable... account). When given, a balanced
     * journal entry is posted: bank account debited for a deposit (credited for a withdrawal) against this account.
     */
    private Long contraAccountId;
}
