package com.famari.finance.serviceimpl.expense;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.finance.dto.expense.ExpenseFilterDto;
import com.famari.finance.dto.expense.ExpenseRequestDto;
import com.famari.finance.dto.expense.ExpenseResponseDto;
import com.famari.finance.dto.expense.ExpenseSummaryDto;
import com.famari.finance.entity.expense.Expense;
import com.famari.finance.mapper.expense.ExpenseMapper;
import com.famari.finance.repository.expense.ExpenseRepository;
import com.famari.finance.service.expense.ExpenseService;
import com.famari.finance.serviceimpl.related.RelatedRecordResolver;
import com.famari.finance.util.AuditDetails;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseServiceImpl implements ExpenseService {

    private static final String MODEL = "Expense";

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final RelatedRecordResolver resolver;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponseDto> search(ExpenseFilterDto filter, Pageable pageable) {
        Specification<Expense> spec = Specification.allOf(
                SpecificationUtil.search(filter.getSearch(),
                        "description", "vendor", "receiptNumber", "category", "vehicle.registrationNumber"),
                SpecificationUtil.equal("category", filter.getCategory()),
                SpecificationUtil.equal("vehicle.id", filter.getVehicleId()),
                SpecificationUtil.equal("paymentMethod", filter.getPaymentMethod()),
                SpecificationUtil.dateBetween("expenseDate", filter.getDateFrom(), filter.getDateTo()));
        return expenseRepository.findAll(spec, pageable).map(expenseMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponseDto getById(Long id) {
        return expenseMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public ExpenseResponseDto create(ExpenseRequestDto request) {
        Expense expense = new Expense();
        apply(expense, request);
        expenseRepository.save(expense);
        auditTrail.log("expense.created", MODEL, expense.getId(), AuditDetails.of(
                "category", expense.getCategory(),
                "amount", expense.getAmount(),
                "expense_date", expense.getExpenseDate(),
                "vehicle_id", expense.getVehicle() != null ? expense.getVehicle().getId() : null));
        return expenseMapper.toDto(expense);
    }

    @Override
    @Transactional
    public ExpenseResponseDto update(Long id, ExpenseRequestDto request) {
        Expense expense = find(id);
        BigDecimal oldAmount = expense.getAmount();
        apply(expense, request);
        expenseRepository.save(expense);
        auditTrail.log("expense.updated", MODEL, expense.getId(), AuditDetails.of(
                "category", expense.getCategory(),
                "old_amount", oldAmount,
                "amount", expense.getAmount()));
        return expenseMapper.toDto(expense);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Expense expense = find(id);
        auditTrail.log("expense.deleted", MODEL, expense.getId(), AuditDetails.of(
                "category", expense.getCategory(),
                "amount", expense.getAmount(),
                "expense_date", expense.getExpenseDate()));
        expenseRepository.delete(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseSummaryDto summary() {
        LocalDate today = LocalDate.now();
        BigDecimal total = MoneyUtil.round(expenseRepository.sumAmount());
        long months = expenseRepository.findDistinctMonths().size();
        List<ExpenseSummaryDto.CategoryTotal> byCategory = expenseRepository.sumByCategory().stream()
                .map(row -> ExpenseSummaryDto.CategoryTotal.builder()
                        .category((String) row[0])
                        .label(ExpenseMapper.categoryLabel((String) row[0]))
                        .total(MoneyUtil.round((BigDecimal) row[1]))
                        .count(((Number) row[2]).longValue())
                        .build())
                .toList();
        return ExpenseSummaryDto.builder()
                .totalExpenses(total)
                .thisMonth(MoneyUtil.round(expenseRepository.sumAmountBetween(
                        DateUtil.startOfMonth(today), DateUtil.endOfMonth(today))))
                .averagePerMonth(MoneyUtil.divide(total, BigDecimal.valueOf(Math.max(1, months))))
                .totalRecords(expenseRepository.count())
                .byCategory(byCategory)
                .build();
    }

    private Expense find(Long id) {
        return expenseRepository.findWithVehicleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));
    }

    private void apply(Expense expense, ExpenseRequestDto request) {
        expense.setCategory(request.getCategory().trim());
        expense.setDescription(request.getDescription().trim());
        expense.setAmount(MoneyUtil.round(request.getAmount()));
        expense.setExpenseDate(request.getExpenseDate());
        expense.setVehicle(resolver.vehicle(request.getVehicleId()));
        expense.setReceiptNumber(StringUtil.trimToNull(request.getReceiptNumber()));
        expense.setVendor(StringUtil.trimToNull(request.getVendor()));
        expense.setPaymentMethod(request.getPaymentMethod());
    }
}
