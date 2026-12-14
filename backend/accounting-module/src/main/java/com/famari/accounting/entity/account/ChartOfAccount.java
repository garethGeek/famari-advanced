package com.famari.accounting.entity.account;

import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "chart_of_accounts" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "chart_of_accounts",
    indexes = {
        @Index(name = "chart_of_accounts_parent_account_id_foreign", columnList = "parent_account_id"),
        @Index(name = "chart_of_accounts_account_type_is_active_index", columnList = "account_type, is_active"),
        @Index(name = "chart_of_accounts_account_code_index", columnList = "account_code")
    })
public class ChartOfAccount extends BaseEntity {

    @Column(name = "account_code", nullable = false, unique = true, length = 20)
    private String accountCode;

    @Column(name = "account_name", nullable = false, length = 255)
    private String accountName;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 50)
    private ChartOfAccountAccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_subtype", nullable = false, length = 50)
    private ChartOfAccountAccountSubtype accountSubtype;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_account_id")
    private ChartOfAccount parentAccount;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "opening_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal openingBalance = new BigDecimal("0.00");

    @Column(name = "current_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal currentBalance = new BigDecimal("0.00");

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_system_account", nullable = false)
    private Boolean isSystemAccount = false;

    @Column(name = "tax_settings", columnDefinition = "TEXT")
    private String taxSettings;
}
