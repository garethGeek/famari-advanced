package com.famari.accounting.mapper.bank;

import com.famari.accounting.dto.bank.BankAccountResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.common.dto.LookupDto;
import org.springframework.stereotype.Component;

/** BankAccount -> DTOs. Call inside a transaction. */
@Component
public class BankAccountMapper {

    public BankAccountResponseDto toDto(BankAccount b) {
        ChartOfAccount account = b.getChartOfAccount();
        return BankAccountResponseDto.builder()
                .id(b.getId())
                .accountName(b.getAccountName())
                .accountNumber(b.getAccountNumber())
                .accountHolderName(b.getAccountHolderName())
                .swiftCode(b.getSwiftCode())
                .bankName(b.getBankName())
                .branch(b.getBranch())
                .accountType(b.getAccountType())
                .currentBalance(b.getCurrentBalance())
                .openingBalance(b.getOpeningBalance())
                .chartOfAccountId(account == null ? null : account.getId())
                .chartOfAccountCode(account == null ? null : account.getAccountCode())
                .chartOfAccountName(account == null ? null : account.getAccountName())
                .isActive(b.getIsActive())
                .isDefault(b.getIsDefault())
                .currency(b.getCurrency())
                .notes(b.getNotes())
                .description(b.getDescription())
                .createdAt(b.getCreatedAt())
                .build();
    }

    /** "CRDB Bank - FAMARI Logistics Current Account (1234567890)". */
    public LookupDto toLookup(BankAccount b) {
        return new LookupDto(b.getId(), b.getBankName() + " - " + b.getAccountName() + " (" + b.getAccountNumber() + ")", b.getCurrency());
    }
}
