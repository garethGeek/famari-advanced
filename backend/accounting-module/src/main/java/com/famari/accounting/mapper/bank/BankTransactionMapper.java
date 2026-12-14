package com.famari.accounting.mapper.bank;

import com.famari.accounting.dto.bank.BankTransactionResponseDto;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.bank.BankTransaction;
import com.famari.accounting.entity.journal.JournalEntry;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** BankTransaction -> DTO (bank account and journal entry must be fetched). */
@Component
public class BankTransactionMapper {

    public BankTransactionResponseDto toDto(BankTransaction t, BigDecimal runningBalance) {
        BankAccount bank = t.getBankAccount();
        JournalEntry journal = t.getJournalEntry();
        return BankTransactionResponseDto.builder()
                .id(t.getId())
                .bankAccountId(bank == null ? null : bank.getId())
                .bankAccountName(bank == null ? null : bank.getAccountName())
                .currency(bank == null ? null : bank.getCurrency())
                .transactionDate(t.getTransactionDate())
                .transactionType(t.getTransactionType())
                .amount(t.getAmount())
                .runningBalance(runningBalance)
                .referenceNumber(t.getReferenceNumber())
                .description(t.getDescription())
                .payeePayer(t.getPayeePayer())
                .isReconciled(t.getIsReconciled())
                .journalEntryId(journal == null ? null : journal.getId())
                .journalNumber(journal == null ? null : journal.getJournalNumber())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
