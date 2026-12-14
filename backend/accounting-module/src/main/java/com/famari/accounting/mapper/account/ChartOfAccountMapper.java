package com.famari.accounting.mapper.account;

import com.famari.accounting.dto.account.ChartOfAccountResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.common.dto.LookupDto;
import org.springframework.stereotype.Component;

/**
 * ChartOfAccount -> DTOs. Call inside a transaction (parent account is lazy).
 */
@Component
public class ChartOfAccountMapper {

    public ChartOfAccountResponseDto toDto(ChartOfAccount a) {
        ChartOfAccount parent = a.getParentAccount();
        return ChartOfAccountResponseDto.builder()
                .id(a.getId())
                .accountCode(a.getAccountCode())
                .accountName(a.getAccountName())
                .fullAccountName(fullName(a))
                .accountType(a.getAccountType())
                .accountSubtype(a.getAccountSubtype())
                .parentAccountId(parent == null ? null : parent.getId())
                .parentAccountCode(parent == null ? null : parent.getAccountCode())
                .parentAccountName(parent == null ? null : parent.getAccountName())
                .description(a.getDescription())
                .openingBalance(a.getOpeningBalance())
                .currentBalance(a.getCurrentBalance())
                .isActive(a.getIsActive())
                .isSystemAccount(a.getIsSystemAccount())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }

    public LookupDto toLookup(ChartOfAccount a) {
        return new LookupDto(a.getId(), fullName(a), a.getAccountCode());
    }

    /** "1110 - Cash in Hand" (PHP getFullAccountNameAttribute). */
    public static String fullName(ChartOfAccount a) {
        return a == null ? null : a.getAccountCode() + " - " + a.getAccountName();
    }
}
