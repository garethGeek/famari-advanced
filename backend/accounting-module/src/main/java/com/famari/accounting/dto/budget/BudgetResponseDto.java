package com.famari.accounting.dto.budget;

import com.famari.accounting.enums.budget.BudgetStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetResponseDto {

    private Long id;
    private String budgetName;
    private String budgetPeriod;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private BudgetStatus status;
    private BigDecimal totalAmount;
    private long lineCount;
    /** Detail / variance endpoints only. */
    private BigDecimal totalActual;
    private BigDecimal totalVariance;
    private BigDecimal variancePercentage;
    private List<BudgetLineResponseDto> lines;
    private LocalDateTime createdAt;
}
