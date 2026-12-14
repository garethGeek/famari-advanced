package com.famari.accounting.dto.bank;

import com.famari.accounting.enums.bank.BankReconciliationStatus;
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
public class BankReconciliationResponseDto {

    private Long id;
    private Long bankAccountId;
    private String bankAccountName;
    private String bankName;
    private String currency;
    private LocalDate reconciliationDate;
    private BigDecimal statementEndingBalance;
    private BigDecimal bookEndingBalance;
    private BigDecimal difference;
    private BankReconciliationStatus status;
    private Long reconciledById;
    private String reconciledByName;
    private String notes;
    private LocalDateTime createdAt;
}
