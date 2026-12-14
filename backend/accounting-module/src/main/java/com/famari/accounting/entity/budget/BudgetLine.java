package com.famari.accounting.entity.budget;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "budget_lines" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "budget_lines",
    indexes = {
        @Index(name = "budget_lines_budget_id_foreign", columnList = "budget_id"),
        @Index(name = "budget_lines_chart_of_account_id_foreign", columnList = "chart_of_account_id")
    })
public class BudgetLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", nullable = false)
    private Budget budget;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chart_of_account_id", nullable = false)
    private ChartOfAccount chartOfAccount;

    @Column(name = "budgeted_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal budgetedAmount;

    @Column(name = "actual_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal actualAmount = new BigDecimal("0.00");

    @Column(name = "variance", nullable = false, precision = 15, scale = 2)
    private BigDecimal variance = new BigDecimal("0.00");

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
