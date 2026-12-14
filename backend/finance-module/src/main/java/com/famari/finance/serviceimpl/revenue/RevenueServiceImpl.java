package com.famari.finance.serviceimpl.revenue;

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
import com.famari.finance.dto.payment.PaymentRequestDto;
import com.famari.finance.dto.revenue.RevenueFilterDto;
import com.famari.finance.dto.revenue.RevenueRequestDto;
import com.famari.finance.dto.revenue.RevenueResponseDto;
import com.famari.finance.dto.revenue.RevenueSummaryDto;
import com.famari.finance.entity.revenue.Revenue;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
import com.famari.finance.mapper.revenue.RevenueMapper;
import com.famari.finance.repository.revenue.RevenueRepository;
import com.famari.finance.service.revenue.RevenueService;
import com.famari.finance.serviceimpl.related.RelatedRecordResolver;
import com.famari.finance.util.AuditDetails;
import com.famari.finance.util.FinanceUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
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
public class RevenueServiceImpl implements RevenueService {

    private static final String MODEL = "Revenue";

    private final RevenueRepository revenueRepository;
    private final RevenueMapper revenueMapper;
    private final RelatedRecordResolver resolver;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<RevenueResponseDto> search(RevenueFilterDto filter, Pageable pageable) {
        Specification<Revenue> spec = Specification.allOf(
                SpecificationUtil.search(filter.getSearch(),
                        "revenueNumber", "description", "referenceNumber", "customer.name"),
                SpecificationUtil.equal("category", filter.getCategory()),
                statusFilter(filter.getStatus()),
                SpecificationUtil.equal("customer.id", filter.getCustomerId()),
                SpecificationUtil.dateBetween("revenueDate", filter.getDateFrom(), filter.getDateTo()));
        return revenueRepository.findAll(spec, pageable).map(revenueMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueResponseDto getById(Long id) {
        return revenueMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public RevenueResponseDto create(RevenueRequestDto request) {
        Revenue revenue = new Revenue();
        apply(revenue, request);
        revenue.setRevenueNumber(nextRevenueNumber());
        revenue.setPaymentStatus(RevenuePaymentStatus.PENDING);
        revenue.setAmountReceived(FinanceUtil.zero());
        revenue.setAmountDue(revenue.getTotalAmount());
        revenueRepository.save(revenue);

        auditTrail.log("revenue.created", MODEL, revenue.getId(), AuditDetails.of(
                "revenue_number", revenue.getRevenueNumber(),
                "category", revenue.getCategory(),
                "total_amount", revenue.getTotalAmount(),
                "currency", revenue.getCurrency()));
        return revenueMapper.toDto(revenue);
    }

    @Override
    @Transactional
    public RevenueResponseDto update(Long id, RevenueRequestDto request) {
        Revenue revenue = find(id);
        BigDecimal oldTotal = revenue.getTotalAmount();
        RevenuePaymentStatus oldStatus = revenue.getPaymentStatus();
        apply(revenue, request);

        BigDecimal received;
        if (request.getAmountReceived() != null) {
            received = MoneyUtil.round(request.getAmountReceived());
        } else if (request.getPaymentStatus() == RevenuePaymentStatus.RECEIVED) {
            received = revenue.getTotalAmount(); // marked as received in the edit form
        } else {
            received = MoneyUtil.round(revenue.getAmountReceived());
        }
        if (received.compareTo(revenue.getTotalAmount()) > 0) {
            throw new BadRequestException("Amount received cannot exceed the total amount");
        }
        revenue.setAmountReceived(received);
        updatePaymentStatus(revenue, request.getPaymentStatus());
        revenueRepository.save(revenue);

        auditTrail.log("revenue.updated", MODEL, revenue.getId(), AuditDetails.of(
                "revenue_number", revenue.getRevenueNumber(),
                "old_total_amount", oldTotal,
                "total_amount", revenue.getTotalAmount(),
                "old_payment_status", oldStatus,
                "payment_status", revenue.getPaymentStatus(),
                "amount_received", revenue.getAmountReceived()));
        return revenueMapper.toDto(revenue);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Revenue revenue = find(id);
        auditTrail.log("revenue.deleted", MODEL, revenue.getId(), AuditDetails.of(
                "revenue_number", revenue.getRevenueNumber(),
                "total_amount", revenue.getTotalAmount()));
        revenueRepository.delete(revenue);
    }

    @Override
    @Transactional
    public RevenueResponseDto recordPayment(Long id, PaymentRequestDto request) {
        Revenue revenue = find(id);
        if (revenue.getPaymentStatus() == RevenuePaymentStatus.RECEIVED) {
            throw new InvalidStateException("This revenue has already been fully received");
        }
        BigDecimal amount = MoneyUtil.round(request.getPaymentAmount());
        BigDecimal due = MoneyUtil.round(revenue.getAmountDue());
        if (amount.compareTo(due) > 0) {
            throw new BadRequestException("Payment amount cannot exceed the amount due (" + revenue.getCurrency()
                    + " " + due.toPlainString() + ")");
        }

        revenue.setAmountReceived(MoneyUtil.add(revenue.getAmountReceived(), amount));
        BigDecimal remaining = MoneyUtil.subtract(revenue.getTotalAmount(), revenue.getAmountReceived());
        if (remaining.signum() <= 0) {
            revenue.setPaymentStatus(RevenuePaymentStatus.RECEIVED);
            revenue.setAmountDue(FinanceUtil.zero());
        } else {
            revenue.setPaymentStatus(RevenuePaymentStatus.PARTIAL);
            revenue.setAmountDue(remaining);
        }
        if (StringUtil.hasText(request.getPaymentMethod())) {
            revenue.setPaymentMethod(request.getPaymentMethod().trim());
        }
        if (StringUtil.hasText(request.getReferenceNumber())) {
            revenue.setReferenceNumber(request.getReferenceNumber().trim());
        }
        revenueRepository.save(revenue);

        auditTrail.log("revenue.payment_recorded", MODEL, revenue.getId(), AuditDetails.of(
                "revenue_number", revenue.getRevenueNumber(),
                "amount", amount,
                "payment_date", request.getPaymentDate(),
                "payment_method", request.getPaymentMethod(),
                "reference_number", request.getReferenceNumber(),
                "notes", request.getNotes(),
                "amount_due", revenue.getAmountDue(),
                "payment_status", revenue.getPaymentStatus()));
        return revenueMapper.toDto(revenue);
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueSummaryDto summary() {
        LocalDate cutoff = LocalDate.now().minusDays(FinanceConstants.REVENUE_OVERDUE_DAYS);
        return RevenueSummaryDto.builder()
                .totalRevenue(MoneyUtil.round(revenueRepository.sumTotalAmount()))
                .pendingRevenue(MoneyUtil.round(revenueRepository.sumAmountDueByStatus(RevenuePaymentStatus.PENDING)))
                .overdueRevenue(MoneyUtil.round(revenueRepository.sumOverdueAmountDue(
                        RevenuePaymentStatus.OVERDUE, RevenuePaymentStatus.PENDING, cutoff)))
                .receivedRevenue(MoneyUtil.round(revenueRepository.sumTotalAmountByStatus(RevenuePaymentStatus.RECEIVED)))
                .totalRecords(revenueRepository.count())
                .build();
    }

    // ---------------------------------------------------------------------------------------------

    private Revenue find(Long id) {
        return revenueRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Revenue", id));
    }

    /** Request -> entity; total = amount + tax (PHP storeRevenue / updateRevenue). */
    private void apply(Revenue revenue, RevenueRequestDto request) {
        BigDecimal amount = MoneyUtil.round(request.getAmount());
        BigDecimal tax = MoneyUtil.round(request.getTaxAmount());
        revenue.setCustomer(resolver.customer(request.getCustomerId()));
        revenue.setTrip(resolver.trip(request.getTripId()));
        revenue.setOrder(resolver.order(request.getOrderId()));
        revenue.setDescription(request.getDescription().trim());
        revenue.setCategory(request.getCategory());
        revenue.setAmount(amount);
        revenue.setTaxAmount(tax);
        revenue.setTotalAmount(MoneyUtil.add(amount, tax));
        revenue.setRevenueDate(request.getRevenueDate());
        revenue.setPaymentMethod(StringUtil.trimToNull(request.getPaymentMethod()));
        revenue.setReferenceNumber(StringUtil.trimToNull(request.getReferenceNumber()));
        revenue.setCurrency(FinanceUtil.currencyOrDefault(request.getCurrency()));
        revenue.setExchangeRate(FinanceUtil.exchangeRateOrDefault(request.getExchangeRate()));
        revenue.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    /**
     * Revenue::updatePaymentStatus: the status follows the amounts. While nothing has been received a requested
     * PENDING/OVERDUE status (edit form) is kept; without one, an old pending revenue becomes overdue.
     */
    private void updatePaymentStatus(Revenue revenue, RevenuePaymentStatus requested) {
        BigDecimal total = MoneyUtil.round(revenue.getTotalAmount());
        BigDecimal received = MoneyUtil.round(revenue.getAmountReceived());
        if (received.compareTo(total) >= 0) {
            revenue.setPaymentStatus(RevenuePaymentStatus.RECEIVED);
            revenue.setAmountDue(FinanceUtil.zero());
        } else if (received.signum() > 0) {
            revenue.setPaymentStatus(RevenuePaymentStatus.PARTIAL);
            revenue.setAmountDue(MoneyUtil.subtract(total, received));
        } else {
            if (requested == RevenuePaymentStatus.PENDING || requested == RevenuePaymentStatus.OVERDUE) {
                revenue.setPaymentStatus(requested);
            } else {
                revenue.setPaymentStatus(RevenuePaymentStatus.PENDING);
                if (RevenueMapper.isOverdue(revenue)) {
                    revenue.setPaymentStatus(RevenuePaymentStatus.OVERDUE);
                }
            }
            revenue.setAmountDue(total);
        }
    }

    /** Status filter; OVERDUE follows Revenue::scopeOverdue. */
    private static Specification<Revenue> statusFilter(RevenuePaymentStatus status) {
        if (status != RevenuePaymentStatus.OVERDUE) {
            return SpecificationUtil.equal("paymentStatus", status);
        }
        LocalDate cutoff = LocalDate.now().minusDays(FinanceConstants.REVENUE_OVERDUE_DAYS);
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("paymentStatus"), RevenuePaymentStatus.OVERDUE),
                cb.and(cb.equal(root.get("paymentStatus"), RevenuePaymentStatus.PENDING),
                        cb.lessThan(root.<LocalDate>get("revenueDate"), cutoff)));
    }

    /** REV-2026120001 (Revenue::generateRevenueNumber, sequence per month). */
    private String nextRevenueNumber() {
        String prefix = FinanceConstants.REVENUE_PREFIX + LocalDate.now().format(DateUtil.YYYYMM);
        String last = revenueRepository.findTopByRevenueNumberStartingWithOrderByRevenueNumberDesc(prefix)
                .map(Revenue::getRevenueNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, FinanceConstants.REVENUE_PADDING);
    }
}
