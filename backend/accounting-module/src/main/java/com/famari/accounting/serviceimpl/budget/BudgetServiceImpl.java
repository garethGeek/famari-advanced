package com.famari.accounting.serviceimpl.budget;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.budget.BudgetLineRequestDto;
import com.famari.accounting.dto.budget.BudgetRequestDto;
import com.famari.accounting.dto.budget.BudgetResponseDto;
import com.famari.accounting.dto.budget.BudgetSummaryDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.budget.Budget;
import com.famari.accounting.entity.budget.BudgetLine;
import com.famari.accounting.enums.budget.BudgetStatus;
import com.famari.accounting.mapper.budget.BudgetMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.budget.BudgetLineCountView;
import com.famari.accounting.repository.budget.BudgetLineMovementView;
import com.famari.accounting.repository.budget.BudgetLineRepository;
import com.famari.accounting.repository.budget.BudgetRepository;
import com.famari.accounting.service.budget.BudgetService;
import com.famari.accounting.util.AccountBalanceUtil;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final BudgetLineRepository lineRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final BudgetMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<BudgetResponseDto> search(String search, BudgetStatus status, LocalDate from, LocalDate to, Pageable pageable) {
        Specification<Budget> spec = Specification
                .where(SpecificationUtil.<Budget>search(search, "budgetName", "budgetPeriod", "description"))
                .and(SpecificationUtil.equal("status", status));
        if (from != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("endDate"), from));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("startDate"), to));
        }
        Page<Budget> page = budgetRepository.findAll(spec, pageable);
        Map<Long, Long> counts = new HashMap<>();
        List<Long> ids = page.getContent().stream().map(Budget::getId).toList();
        if (!ids.isEmpty()) {
            for (BudgetLineCountView v : lineRepository.countByBudgetIds(ids)) {
                counts.put(v.getBudgetId(), v.getLineCount());
            }
        }
        return page.map(b -> mapper.toListDto(b, counts.getOrDefault(b.getId(), 0L)));
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetSummaryDto summary() {
        LocalDate today = DateUtil.today();
        return BudgetSummaryDto.builder()
                .totalBudgets(budgetRepository.count())
                .activeBudgets(budgetRepository.countByStatus(BudgetStatus.ACTIVE))
                .thisYearBudgets(budgetRepository.countOverlapping(DateUtil.startOfYear(today), DateUtil.endOfYear(today)))
                .totalBudgetedAmount(MoneyUtil.round(budgetRepository.sumTotalAmount()))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponseDto getById(Long id) {
        Budget budget = find(id);
        return mapper.toDto(budget, actuals(List.of(budget)));
    }

    @Override
    @Transactional
    public BudgetResponseDto create(BudgetRequestDto request) {
        Budget budget = new Budget();
        budget.setStatus(request.getStatus() == null ? BudgetStatus.DRAFT : request.getStatus());
        apply(budget, request);
        budgetRepository.save(budget);
        auditTrail.log("budget.created", "Budget", budget.getId(),
                Map.of("budget_name", budget.getBudgetName(), "total", budget.getTotalAmount()));
        return mapper.toDto(budget, Map.of());
    }

    @Override
    @Transactional
    public BudgetResponseDto update(Long id, BudgetRequestDto request) {
        Budget budget = find(id);
        if (request.getStatus() != null) {
            budget.setStatus(request.getStatus());
        }
        apply(budget, request);
        budgetRepository.saveAndFlush(budget);
        auditTrail.log("budget.updated", "Budget", id, Map.of("budget_name", budget.getBudgetName(), "total", budget.getTotalAmount()));
        return mapper.toDto(budget, actuals(List.of(budget)));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Budget budget = find(id);
        budgetRepository.delete(budget);
        auditTrail.log("budget.deleted", "Budget", id, Map.of("budget_name", budget.getBudgetName()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponseDto> varianceAnalysis(BudgetStatus status) {
        List<Budget> budgets = budgetRepository.findAllWithLines().stream()
                .filter(b -> status == null || b.getStatus() == status)
                .toList();
        Map<Long, BigDecimal> actuals = actuals(budgets);
        return budgets.stream().map(b -> mapper.toDto(b, actuals)).toList();
    }

    private Budget find(Long id) {
        return budgetRepository.findWithLinesById(id).orElseThrow(() -> new ResourceNotFoundException("Budget", id));
    }

    /** Actual amount per budget line id, signed by the account's normal balance (one query for all budgets). */
    private Map<Long, BigDecimal> actuals(Collection<Budget> budgets) {
        Map<Long, BigDecimal> result = new HashMap<>();
        if (budgets.isEmpty()) {
            return result;
        }
        Map<Long, BudgetLine> lines = budgets.stream().flatMap(b -> b.getLines().stream())
                .filter(l -> l.getId() != null)
                .collect(Collectors.toMap(BudgetLine::getId, Function.identity()));
        List<Long> ids = budgets.stream().map(Budget::getId).toList();
        for (BudgetLineMovementView v : lineRepository.sumActuals(ids, AccountingConstants.LEDGER_STATUSES)) {
            BudgetLine line = lines.get(v.getLineId());
            if (line != null) {
                result.put(v.getLineId(), AccountBalanceUtil.balanceEffect(line.getChartOfAccount().getAccountType(), v.getDebit(), v.getCredit()));
            }
        }
        return result;
    }

    /** Header fields plus lines: existing lines are updated by account, missing ones removed, new ones added. */
    private void apply(Budget budget, BudgetRequestDto request) {
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new BadRequestException("The end date must be after the start date.");
        }
        Set<Long> seen = new HashSet<>();
        for (BudgetLineRequestDto line : request.getBudgetLines()) {
            if (!seen.add(line.getAccountId())) {
                throw new BadRequestException("Each account can appear only once in a budget.");
            }
        }
        Map<Long, ChartOfAccount> accounts = chartOfAccountRepository.findAllById(seen).stream()
                .collect(Collectors.toMap(ChartOfAccount::getId, Function.identity()));
        for (Long accountId : seen) {
            if (!accounts.containsKey(accountId)) {
                throw new ResourceNotFoundException("Account", accountId);
            }
        }

        budget.setBudgetName(request.getBudgetName().trim());
        budget.setBudgetPeriod(request.getBudgetPeriod().trim());
        budget.setDescription(StringUtil.trimToNull(request.getDescription()));
        budget.setStartDate(request.getStartDate());
        budget.setEndDate(request.getEndDate());

        Map<Long, BudgetLine> existing = new LinkedHashMap<>();
        budget.getLines().forEach(l -> existing.put(l.getChartOfAccount().getId(), l));
        budget.getLines().removeIf(l -> !seen.contains(l.getChartOfAccount().getId()));
        BigDecimal total = BigDecimal.ZERO;
        for (BudgetLineRequestDto req : request.getBudgetLines()) {
            BudgetLine line = existing.get(req.getAccountId());
            if (line == null) {
                line = new BudgetLine();
                line.setBudget(budget);
                line.setChartOfAccount(accounts.get(req.getAccountId()));
                budget.getLines().add(line);
            }
            line.setBudgetedAmount(MoneyUtil.round(req.getBudgetedAmount()));
            line.setNotes(StringUtil.trimToNull(req.getNotes()));
            total = MoneyUtil.add(total, line.getBudgetedAmount());
        }
        budget.setTotalAmount(total);
    }
}
