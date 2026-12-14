package com.famari.accounting.dto.bank;

import com.famari.accounting.enums.bank.BankAccountAccountType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BankAccountRequestDto {

    @NotBlank
    @Size(max = 255)
    private String accountName;

    @NotBlank
    @Size(max = 255)
    private String accountNumber;

    @Size(max = 255)
    private String accountHolderName;

    @Size(max = 255)
    private String swiftCode;

    @NotBlank
    @Size(max = 255)
    private String bankName;

    @Size(max = 255)
    private String branch;

    @NotNull
    private BankAccountAccountType accountType;

    /** Used as the starting balance on create; changing it later shifts the current balance by the difference. */
    @Digits(integer = 13, fraction = 2)
    private BigDecimal openingBalance;

    /** General-ledger (asset) account of the bank account. */
    @NotNull
    private Long chartOfAccountId;

    @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter currency code")
    private String currency;

    private Boolean isActive;

    private Boolean isDefault;

    @Size(max = 2000)
    private String notes;

    @Size(max = 2000)
    private String description;
}
