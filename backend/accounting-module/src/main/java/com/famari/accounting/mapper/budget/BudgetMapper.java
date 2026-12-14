package com.famari.accounting.mapper.budget;

import com.famari.accounting.dto.budget.BudgetLineResponseDto;
import com.famari.accounting.dto.budget.BudgetResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.budget.Budget;
import com.famari.accounting.entity.budget.BudgetLine;
import com.famari.common.util.MoneyUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Budget -> DTOs. Call inside a transaction. */
@Component
public class BudgetMapper {

    public BudgetResponseDto toListDto(Budget b, long lineCount) {
        return BudgetResponseDto.builder()
                .id(b.getId())
                .budgetName(b.getBudgetName())
                .budgetPeriod(b.getBudgetPeriod())
                .description(b.getDescription())
                .startDate(b.getStartDate())
                .endDate(b.getEndDate())
                .status(b.getStatus())
                .totalAmount(b.getTotalAmount())
                .lineCount(lineCount)
                .createdAt(b.getCreatedAt())
                .build();
    }

    /**
     * Budget with lines and actuals (PHP varianceAnalysis): variance = actual - budgeted,
     * variance % = variance / budgeted * 100.
     *
     * @param actuals actual amount per budget line id (missing = 0)
     */
    public BudgetResponseDto toDto(Budget b, Map<Long, BigDecimal> actuals) {
        List<BudgetLineResponseDto> lines = b.getLines().stream()
                .sorted(Comparator.comparing((BudgetLine l) -> l.getChartOfAccount().getAccountCode())
                        .thenComparing(BudgetLine::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(l -> toLineDto(l, actuals.getOrDefault(l.getId(), BigDecimal.ZERO)))
                .toList();
        BigDecimal totalActual = lines.stream().map(BudgetLineResponseDto::getActualAmount).reduce(BigDecimal.ZERO, MoneyUtil::add);
        BigDecimal totalVariance = MoneyUtil.subtract(totalActual, b.getTotalAmount());
        BudgetResponseDto dto = toListDto(b, lines.size());
        dto.setLines(lines);
        dto.setTotalActual(totalActual);
        dto.setTotalVariance(totalVariance);
        dto.setVariancePercentage(MoneyUtil.percentage(totalVariance, b.getTotalAmount()));
        return dto;
    }

    public BudgetLineResponseDto toLineDto(BudgetLine l, BigDecimal actual) {
        ChartOfAccount account = l.getChartOfAccount();
        BigDecimal actualAmount = MoneyUtil.round(actual);
        BigDecimal variance = MoneyUtil.subtract(actualAmount, l.getBudgetedAmount());
        return BudgetLineResponseDto.builder()
                .id(l.getId())
                .accountId(account.getId())
                .accountCode(account.getAccountCode())
                .accountName(account.getAccountName())
                .accountType(account.getAccountType())
                .budgetedAmount(l.getBudgetedAmount())
                .actualAmount(actualAmount)
                .variance(variance)
                .variancePercentage(MoneyUtil.percentage(variance, l.getBudgetedAmount()))
                .notes(l.getNotes())
                .build();
    }
}
