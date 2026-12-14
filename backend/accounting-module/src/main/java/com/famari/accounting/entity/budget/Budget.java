package com.famari.accounting.entity.budget;

import com.famari.accounting.enums.budget.BudgetStatus;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "budgets" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "budgets")
public class Budget extends BaseEntity {

    @Column(name = "budget_name", nullable = false, length = 255)
    private String budgetName;

    /** Free-text period label (e.g. "FY 2026", "Q1 2026"). Not in the MySQL table; PHP validated and saved budget_period. */
    @Column(name = "budget_period", length = 100)
    private String budgetPeriod;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private BudgetStatus status = BudgetStatus.DRAFT;

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount = new BigDecimal("0.00");

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BudgetLine> lines = new ArrayList<>();
}
