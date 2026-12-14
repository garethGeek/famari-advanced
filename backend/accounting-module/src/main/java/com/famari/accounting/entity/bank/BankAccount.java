package com.famari.accounting.entity.bank;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.enums.bank.BankAccountAccountType;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "bank_accounts" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bank_accounts",
    uniqueConstraints = {
        @UniqueConstraint(name = "bank_accounts_account_number_bank_name_unique", columnNames = {"account_number", "bank_name"})
    },
    indexes = {
        @Index(name = "bank_accounts_chart_of_account_id_foreign", columnList = "chart_of_account_id"),
        @Index(name = "bank_accounts_currency_index", columnList = "currency"),
        @Index(name = "bank_accounts_is_default_index", columnList = "is_default")
    })
public class BankAccount extends BaseEntity {

    @Column(name = "account_name", nullable = false, length = 255)
    private String accountName;

    @Column(name = "account_number", nullable = false, length = 255)
    private String accountNumber;

    @Column(name = "account_holder_name", length = 255)
    private String accountHolderName;

    @Column(name = "swift_code", length = 255)
    private String swiftCode;

    @Column(name = "bank_name", nullable = false, length = 255)
    private String bankName;

    @Column(name = "branch", length = 255)
    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 50)
    private BankAccountAccountType accountType;

    @Column(name = "current_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal currentBalance = new BigDecimal("0.00");

    @Column(name = "opening_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal openingBalance = new BigDecimal("0.00");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chart_of_account_id", nullable = false)
    private ChartOfAccount chartOfAccount;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}
