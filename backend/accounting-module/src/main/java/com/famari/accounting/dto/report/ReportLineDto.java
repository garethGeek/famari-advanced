package com.famari.accounting.dto.report;

import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportLineDto {

    private Long accountId;
    private String accountCode;
    private String accountName;
    private ChartOfAccountAccountSubtype accountSubtype;
    private BigDecimal amount;
}
