package com.famari.accounting.dto.account;

import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChartOfAccountResponseDto {

    private Long id;
    private String accountCode;
    private String accountName;
    /** "1110 - Cash in Hand" (PHP full_account_name accessor). */
    private String fullAccountName;
    private ChartOfAccountAccountType accountType;
    private ChartOfAccountAccountSubtype accountSubtype;
    private Long parentAccountId;
    private String parentAccountCode;
    private String parentAccountName;
    private String description;
    private BigDecimal openingBalance;
    private BigDecimal currentBalance;
    private Boolean isActive;
    private Boolean isSystemAccount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
