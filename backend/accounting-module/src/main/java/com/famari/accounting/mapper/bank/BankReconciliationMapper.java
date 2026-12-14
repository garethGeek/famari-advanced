package com.famari.accounting.mapper.bank;

import com.famari.accounting.dto.bank.BankReconciliationResponseDto;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.bank.BankReconciliation;
import com.famari.uaa.entity.user.User;
import org.springframework.stereotype.Component;

/** BankReconciliation -> DTO (bank account and user must be fetched). */
@Component
public class BankReconciliationMapper {

    public BankReconciliationResponseDto toDto(BankReconciliation r) {
        BankAccount bank = r.getBankAccount();
        User user = r.getReconciledBy();
        return BankReconciliationResponseDto.builder()
                .id(r.getId())
                .bankAccountId(bank == null ? null : bank.getId())
                .bankAccountName(bank == null ? null : bank.getAccountName())
                .bankName(bank == null ? null : bank.getBankName())
                .currency(bank == null ? null : bank.getCurrency())
                .reconciliationDate(r.getReconciliationDate())
                .statementEndingBalance(r.getStatementEndingBalance())
                .bookEndingBalance(r.getBookEndingBalance())
                .difference(r.getDifference())
                .status(r.getStatus())
                .reconciledById(user == null ? null : user.getId())
                .reconciledByName(user == null ? null : user.getName())
                .notes(r.getNotes())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
