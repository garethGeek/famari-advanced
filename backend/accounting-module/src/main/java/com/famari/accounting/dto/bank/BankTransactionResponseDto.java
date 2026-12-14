package com.famari.accounting.dto.bank;

import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankTransactionResponseDto {

    private Long id;
    private Long bankAccountId;
    private String bankAccountName;
    private String currency;
    private LocalDate transactionDate;
    private BankTransactionTransactionType transactionType;
    private BigDecimal amount;
    /** Balance of the bank account after this transaction (opening balance + transactions in date order). */
    private BigDecimal runningBalance;
    private String referenceNumber;
    private String description;
    private String payeePayer;
    private Boolean isReconciled;
    private Long journalEntryId;
    private String journalNumber;
    private LocalDateTime createdAt;
}
