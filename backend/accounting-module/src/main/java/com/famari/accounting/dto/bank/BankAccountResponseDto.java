package com.famari.accounting.dto.bank;

import com.famari.accounting.enums.bank.BankAccountAccountType;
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
public class BankAccountResponseDto {

    private Long id;
    private String accountName;
    private String accountNumber;
    private String accountHolderName;
    private String swiftCode;
    private String bankName;
    private String branch;
    private BankAccountAccountType accountType;
    private BigDecimal currentBalance;
    private BigDecimal openingBalance;
    private Long chartOfAccountId;
    private String chartOfAccountCode;
    private String chartOfAccountName;
    private Boolean isActive;
    private Boolean isDefault;
    private String currency;
    private String notes;
    private String description;
    private LocalDateTime createdAt;
}
