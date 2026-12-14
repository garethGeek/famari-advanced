package com.famari.accounting.dto.journal;

import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JournalLineResponseDto {

    private Long id;
    private Long accountId;
    private String accountCode;
    private String accountName;
    private ChartOfAccountAccountType accountType;
    private String description;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
}
