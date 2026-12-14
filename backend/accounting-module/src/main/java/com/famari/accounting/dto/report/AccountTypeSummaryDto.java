package com.famari.accounting.dto.report;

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
public class AccountTypeSummaryDto {

    private ChartOfAccountAccountType accountType;
    private BigDecimal total;
    private long count;
}
