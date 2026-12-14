package com.famari.finance.dto.related;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Bank account a cash receipt was deposited to.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankAccountSummaryDto {

    private Long id;
    private String accountName;
    private String accountNumber;
    private String bankName;
}
