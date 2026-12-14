package com.famari.accounting.dto.account;

import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/** Create/update an account (PHP AccountingController@storeAccount rules). */
@Data
public class ChartOfAccountRequestDto {

    @NotBlank
    @Size(max = 20)
    private String accountCode;

    @NotBlank
    @Size(max = 255)
    private String accountName;

    @NotNull
    private ChartOfAccountAccountType accountType;

    /** Optional; defaults to the usual subtype of the account type. */
    private ChartOfAccountAccountSubtype accountSubtype;

    private Long parentAccountId;

    @Size(max = 2000)
    private String description;

    @Digits(integer = 13, fraction = 2)
    private BigDecimal openingBalance;

    /** Defaults to true on create. */
    private Boolean isActive;
}
