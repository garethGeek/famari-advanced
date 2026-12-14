package com.famari.finance.serviceimpl.income;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.finance.constants.FinanceConstants;
import com.famari.finance.dto.income.IncomeFilterDto;
import com.famari.finance.dto.income.IncomeRequestDto;
import com.famari.finance.dto.income.IncomeResponseDto;
import com.famari.finance.dto.income.IncomeSummaryDto;
import com.famari.finance.dto.payment.PaymentRequestDto;
import com.famari.finance.entity.income.Income;
import com.famari.finance.enums.income.IncomeFrequency;
import com.famari.finance.enums.income.IncomePaymentStatus;
import com.famari.finance.mapper.income.IncomeMapper;
import com.famari.finance.repository.income.IncomeRepository;
import com.famari.finance.service.income.IncomeService;
import com.famari.finance.serviceimpl.related.RelatedRecordResolver;
import com.famari.finance.util.AuditDetails;
import com.famari.finance.util.FinanceUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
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
public class IncomeServiceImpl implements IncomeService {

    private static final String MODEL = "Income";

    private final IncomeRepository incomeRepository;
    private final IncomeMapper incomeMapper;
    private final RelatedRecordResolver resolver;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<IncomeResponseDto> search(IncomeFilterDto filter, Pageable pageable) {
        Specification<Income> spec = Specification.allOf(
                SpecificationUtil.search(filter.getSearch(),
                        "incomeNumber", "title", "invoiceNumber", "referenceNumber", "customer.name"),
                SpecificationUtil.equal("category", filter.getCategory()),
                statusFilter(filter.getStatus()),
                SpecificationUtil.equal("incomeType", filter.getIncomeType()),
                SpecificationUtil.equal("customer.id", filter.getCustomerId()),
                SpecificationUtil.isTrue("isRecurring", filter.getIsRecurring()),
                SpecificationUtil.dateBetween("incomeDate", filter.getDateFrom(), filter.getDateTo()));
        return incomeRepository.findAll(spec, pageable).map(incomeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public IncomeResponseDto getById(Long id) {
        return incomeMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public IncomeResponseDto create(IncomeRequestDto request) {
        Income income = new Income();
        apply(income, request);
        income.setIncomeNumber(nextIncomeNumber());
        income.setPaymentStatus(IncomePaymentStatus.PENDING);
        income.setAmountReceived(FinanceUtil.zero());
        income.setAmountDue(income.getNetAmount());
        income.setIsActive(true);
        income.setNextOccurrence(Boolean.TRUE.equals(income.getIsRecurring())
                ? advance(income.getIncomeDate(), income.getFrequency()) : null);
        incomeRepository.save(income);

        auditTrail.log("income.created", MODEL, income.getId(), AuditDetails.of(
                "income_number", income.getIncomeNumber(),
                "title", income.getTitle(),
                "net_amount", income.getNetAmount(),
                "currency", income.getCurrency()));
        return incomeMapper.toDto(income);
    }

    @Override
    @Transactional
    public IncomeResponseDto update(Long id, IncomeRequestDto request) {
        Income income = find(id);
        boolean wasRecurring = Boolean.TRUE.equals(income.getIsRecurring());
        LocalDate oldDate = income.getIncomeDate();
        IncomeFrequency oldFrequency = income.getFrequency();
        BigDecimal oldNet = income.getNetAmount();

        apply(income, request);
        refreshPaymentState(income);

        // Keep the schedule unless the recurrence settings changed (a generated occurrence must not be generated twice)
        if (!Boolean.TRUE.equals(income.getIsRecurring())) {
            income.setNextOccurrence(null);
        } else if (!wasRecurring || !Objects.equals(oldDate, income.getIncomeDate())
                || oldFrequency != income.getFrequency()) {
            income.setNextOccurrence(advance(income.getIncomeDate(), income.getFrequency()));
        }
        incomeRepository.save(income);

        auditTrail.log("income.updated", MODEL, income.getId(), AuditDetails.of(
                "income_number", income.getIncomeNumber(),
                "old_net_amount", oldNet,
                "net_amount", income.getNetAmount(),
                "amount_due", income.getAmountDue(),
                "payment_status", income.getPaymentStatus()));
        return incomeMapper.toDto(income);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Income income = find(id);
        auditTrail.log("income.deleted", MODEL, income.getId(), AuditDetails.of(
                "income_number", income.getIncomeNumber(),
                "title", income.getTitle(),
                "net_amount", income.getNetAmount()));
        incomeRepository.delete(income);
    }

    @Override
    @Transactional
    public IncomeResponseDto recordPayment(Long id, PaymentRequestDto request) {
        Income income = find(id);
        if (income.getPaymentStatus() == IncomePaymentStatus.RECEIVED) {
            throw new InvalidStateException("This income has already been fully received");
        }
        if (income.getPaymentStatus() == IncomePaymentStatus.CANCELLED) {
            throw new InvalidStateException("A payment cannot be recorded on a cancelled income");
        }
        BigDecimal amount = MoneyUtil.round(request.getPaymentAmount());
        BigDecimal due = MoneyUtil.zeroIfNull(income.getAmountDue());
        if (amount.compareTo(due) > 0) {
            throw new BadRequestException("Payment amount cannot exceed the amount due (" + income.getCurrency()
                    + " " + MoneyUtil.round(due).toPlainString() + ")");
        }

        // Income::markAsReceived
        income.setAmountReceived(MoneyUtil.add(income.getAmountReceived(), amount));
        BigDecimal remaining = MoneyUtil.subtract(income.getNetAmount(), income.getAmountReceived());
        if (remaining.signum() <= 0) {
            income.setPaymentStatus(IncomePaymentStatus.RECEIVED);
            income.setAmountDue(FinanceUtil.zero());
        } else {
            income.setPaymentStatus(IncomePaymentStatus.PARTIAL);
            income.setAmountDue(remaining);
        }
        if (StringUtil.hasText(request.getPaymentMethod())) {
            income.setPaymentMethod(request.getPaymentMethod().trim());
        }
        if (StringUtil.hasText(request.getReferenceNumber())) {
            income.setReferenceNumber(request.getReferenceNumber().trim());
        }
        incomeRepository.save(income);

        auditTrail.log("income.payment_recorded", MODEL, income.getId(), AuditDetails.of(
                "income_number", income.getIncomeNumber(),
                "amount", amount,
                "payment_date", request.getPaymentDate(),
                "payment_method", request.getPaymentMethod(),
                "reference_number", request.getReferenceNumber(),
                "notes", request.getNotes(),
                "amount_due", income.getAmountDue(),
                "payment_status", income.getPaymentStatus()));
        return incomeMapper.toDto(income);
    }

    @Override
    @Transactional
    public IncomeResponseDto createNextOccurrence(Long id) {
        Income source = find(id);
        if (!Boolean.TRUE.equals(source.getIsRecurring()) || source.getNextOccurrence() == null) {
            throw new InvalidStateException("Only a recurring income with a scheduled next occurrence can be copied");
        }
        LocalDate nextDate = source.getNextOccurrence();

        Income next = new Income();
        next.setIncomeNumber(nextIncomeNumber());
        next.setTitle(source.getTitle());
        next.setDescription(source.getDescription());
        next.setCustomer(source.getCustomer());
        next.setTrip(source.getTrip());
        next.setOrder(source.getOrder());
        next.setCategory(source.getCategory());
        next.setIncomeType(source.getIncomeType());
        next.setGrossAmount(source.getGrossAmount());
        next.setTaxAmount(source.getTaxAmount());
        next.setDiscountAmount(source.getDiscountAmount());
        next.setNetAmount(source.getNetAmount());
        next.setIncomeDate(nextDate);
        // Keep the same payment window as the source record
        next.setDueDate(source.getDueDate() == null ? null
                : source.getDueDate().plusDays(DateUtil.daysBetween(source.getIncomeDate(), nextDate)));
        next.setPaymentStatus(IncomePaymentStatus.PENDING);
        next.setAmountReceived(FinanceUtil.zero());
        next.setAmountDue(source.getNetAmount());
        next.setPaymentMethod(source.getPaymentMethod());
        next.setReferenceNumber(null);
        next.setInvoiceNumber(source.getInvoiceNumber());
        next.setCurrency(source.getCurrency());
        next.setExchangeRate(source.getExchangeRate());
        next.setFrequency(source.getFrequency());
        next.setIsRecurring(true);
        next.setIsActive(source.getIsActive());
        next.setNotes(source.getNotes());
        next.setMetadata(source.getMetadata());
        next.setNextOccurrence(advance(nextDate, source.getFrequency()));
        incomeRepository.save(next);

        // The schedule now continues from the new record, so the source cannot generate the same date twice
        source.setNextOccurrence(null);
        incomeRepository.save(source);

        auditTrail.log("income.next_occurrence_created", MODEL, next.getId(), AuditDetails.of(
                "source_income_id", source.getId(),
                "source_income_number", source.getIncomeNumber(),
                "income_number", next.getIncomeNumber(),
                "income_date", nextDate));
        return incomeMapper.toDto(next);
    }

    @Override
    @Transactional(readOnly = true)
    public IncomeSummaryDto summary() {
        return IncomeSummaryDto.builder()
                .totalIncome(MoneyUtil.round(incomeRepository.sumNetAmountExcludingStatus(IncomePaymentStatus.CANCELLED)))
                .pendingIncome(MoneyUtil.round(incomeRepository.sumAmountDueByStatus(IncomePaymentStatus.PENDING)))
                .overdueIncome(MoneyUtil.round(incomeRepository.sumOverdueAmountDue(
                        IncomePaymentStatus.OVERDUE, IncomePaymentStatus.PENDING, LocalDate.now())))
                .receivedIncome(MoneyUtil.round(incomeRepository.sumNetAmountByStatus(IncomePaymentStatus.RECEIVED)))
                .totalRecords(incomeRepository.count())
                .build();
    }

    // ---------------------------------------------------------------------------------------------

    private Income find(Long id) {
        return incomeRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income", id));
    }

    /** Request -> entity, with the PHP defaults and net = gross - discount + tax. */
    private void apply(Income income, IncomeRequestDto request) {
        BigDecimal gross = MoneyUtil.round(request.getGrossAmount());
        BigDecimal tax = MoneyUtil.round(request.getTaxAmount());
        BigDecimal discount = MoneyUtil.round(request.getDiscountAmount());
        BigDecimal net = MoneyUtil.add(MoneyUtil.subtract(gross, discount), tax);
        if (net.signum() < 0) {
            throw new BadRequestException("The discount may not be larger than the gross amount plus tax");
        }
        boolean recurring = Boolean.TRUE.equals(request.getIsRecurring());

        income.setTitle(request.getTitle().trim());
        income.setDescription(StringUtil.trimToNull(request.getDescription()));
        income.setCustomer(resolver.customer(request.getCustomerId()));
        income.setTrip(resolver.trip(request.getTripId()));
        income.setOrder(resolver.order(request.getOrderId()));
        income.setCategory(request.getCategory());
        income.setIncomeType(request.getIncomeType());
        income.setGrossAmount(gross);
        income.setTaxAmount(tax);
        income.setDiscountAmount(discount);
        income.setNetAmount(net);
        income.setIncomeDate(request.getIncomeDate());
        income.setDueDate(request.getDueDate());
        income.setPaymentMethod(StringUtil.trimToNull(request.getPaymentMethod()));
        income.setReferenceNumber(StringUtil.trimToNull(request.getReferenceNumber()));
        income.setInvoiceNumber(StringUtil.trimToNull(request.getInvoiceNumber()));
        income.setCurrency(FinanceUtil.currencyOrDefault(request.getCurrency()));
        income.setExchangeRate(FinanceUtil.exchangeRateOrDefault(request.getExchangeRate()));
        income.setIsRecurring(recurring);
        income.setFrequency(recurring && request.getFrequency() != null ? request.getFrequency() : IncomeFrequency.ONE_TIME);
        income.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    /** After the amounts change: amount due = net - received, and the status follows the amounts. */
    private void refreshPaymentState(Income income) {
        BigDecimal received = MoneyUtil.round(income.getAmountReceived());
        BigDecimal due = MoneyUtil.subtract(income.getNetAmount(), received);
        income.setAmountDue(FinanceUtil.notNegative(due));
        if (income.getPaymentStatus() == IncomePaymentStatus.CANCELLED) {
            return;
        }
        if (received.signum() > 0) {
            income.setPaymentStatus(income.getAmountDue().signum() == 0
                    ? IncomePaymentStatus.RECEIVED : IncomePaymentStatus.PARTIAL);
        } else if (income.getPaymentStatus() == IncomePaymentStatus.RECEIVED
                || income.getPaymentStatus() == IncomePaymentStatus.PARTIAL) {
            income.setPaymentStatus(IncomePaymentStatus.PENDING);
        }
    }

    /** Status filter; OVERDUE follows Income::scopeOverdue. */
    private static Specification<Income> statusFilter(IncomePaymentStatus status) {
        if (status != IncomePaymentStatus.OVERDUE) {
            return SpecificationUtil.equal("paymentStatus", status);
        }
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("paymentStatus"), IncomePaymentStatus.OVERDUE),
                cb.and(cb.equal(root.get("paymentStatus"), IncomePaymentStatus.PENDING),
                        cb.lessThan(root.<LocalDate>get("dueDate"), LocalDate.now())));
    }

    /** Next date of a recurring income (null for ONE_TIME). */
    static LocalDate advance(LocalDate date, IncomeFrequency frequency) {
        if (date == null || frequency == null) {
            return null;
        }
        return switch (frequency) {
            case DAILY -> date.plusDays(1);
            case WEEKLY -> date.plusWeeks(1);
            case MONTHLY -> date.plusMonths(1);
            case QUARTERLY -> date.plusMonths(3);
            case ANNUALLY -> date.plusYears(1);
            case ONE_TIME -> null;
        };
    }

    /** INC-2026-00001 (Income::generateIncomeNumber, sequence per year). */
    private String nextIncomeNumber() {
        String prefix = FinanceConstants.INCOME_PREFIX + LocalDate.now().getYear() + "-";
        String last = incomeRepository.findTopByIncomeNumberStartingWithOrderByIncomeNumberDesc(prefix)
                .map(Income::getIncomeNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, FinanceConstants.INCOME_PADDING);
    }
}
