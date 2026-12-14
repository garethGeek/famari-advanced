package com.famari.finance.serviceimpl.invoice;

import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.CustomerPayment;
import com.famari.accounting.entity.receivable.InvoiceLineItem;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.accounting.repository.receivable.CustomerInvoiceRepository;
import com.famari.accounting.repository.receivable.CustomerPaymentRepository;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.finance.constants.FinanceConstants;
import com.famari.finance.dto.invoice.InvoiceFilterDto;
import com.famari.finance.dto.invoice.InvoiceLineItemRequestDto;
import com.famari.finance.dto.invoice.InvoicePaymentRequestDto;
import com.famari.finance.dto.invoice.InvoiceRequestDto;
import com.famari.finance.dto.invoice.InvoiceResponseDto;
import com.famari.finance.dto.invoice.InvoiceSummaryDto;
import com.famari.finance.mapper.invoice.FinanceInvoiceMapper;
import com.famari.finance.repository.invoice.FinanceInvoiceQueryRepository;
import com.famari.finance.service.invoice.FinanceInvoiceService;
import com.famari.finance.serviceimpl.related.RelatedRecordResolver;
import com.famari.finance.util.AuditDetails;
import com.famari.finance.util.FinanceUtil;
import jakarta.persistence.criteria.JoinType;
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
public class FinanceInvoiceServiceImpl implements FinanceInvoiceService {

    private static final String MODEL = "CustomerInvoice";
    /** Statuses that become overdue once the due date has passed. */
    private static final List<CustomerInvoiceStatus> OPEN_STATUSES =
            List.of(CustomerInvoiceStatus.PENDING, CustomerInvoiceStatus.PARTIAL);

    private final CustomerInvoiceRepository invoiceRepository;
    private final CustomerPaymentRepository paymentRepository;
    private final FinanceInvoiceQueryRepository invoiceQueries;
    private final FinanceInvoiceMapper invoiceMapper;
    private final RelatedRecordResolver resolver;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceResponseDto> search(InvoiceFilterDto filter, Pageable pageable) {
        Specification<CustomerInvoice> spec = Specification.allOf(
                fetchRelations(),
                SpecificationUtil.search(filter.getSearch(), "invoiceNumber", "customer.name", "paymentTerms"),
                statusFilter(filter.getStatus()),
                SpecificationUtil.equal("customer.id", filter.getCustomerId()),
                SpecificationUtil.dateBetween("invoiceDate", filter.getDateFrom(), filter.getDateTo()));
        return invoiceRepository.findAll(spec, pageable).map(invoiceMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponseDto getById(Long id) {
        return toDetail(find(id));
    }

    @Override
    @Transactional
    public InvoiceResponseDto create(InvoiceRequestDto request) {
        CustomerInvoice invoice = new CustomerInvoice();
        apply(invoice, request);
        invoice.setInvoiceNumber(nextInvoiceNumber());
        invoice.setStatus(CustomerInvoiceStatus.PENDING);
        invoice.setAmountPaid(FinanceUtil.zero());
        invoice.setAmountDue(invoice.getTotalAmount());
        invoiceRepository.save(invoice);

        auditTrail.log("invoice.created", MODEL, invoice.getId(), AuditDetails.of(
                "invoice_number", invoice.getInvoiceNumber(),
                "customer_id", invoice.getCustomer().getId(),
                "total_amount", invoice.getTotalAmount(),
                "currency", invoice.getCurrency(),
                "line_items", invoice.getLineItems().size()));
        return toDetail(invoice);
    }

    @Override
    @Transactional
    public InvoiceResponseDto update(Long id, InvoiceRequestDto request) {
        CustomerInvoice invoice = find(id);
        BigDecimal oldTotal = invoice.getTotalAmount();
        apply(invoice, request);

        BigDecimal paid = MoneyUtil.round(invoice.getAmountPaid());
        if (paid.compareTo(invoice.getTotalAmount()) > 0) {
            throw new BadRequestException("The invoice total cannot be lower than the amount already paid ("
                    + invoice.getCurrency() + " " + paid.toPlainString() + ")");
        }
        invoice.setAmountDue(MoneyUtil.subtract(invoice.getTotalAmount(), paid));
        if (paid.signum() > 0) {
            boolean fullyPaid = invoice.getAmountDue().signum() == 0;
            invoice.setStatus(fullyPaid ? CustomerInvoiceStatus.PAID : CustomerInvoiceStatus.PARTIAL);
            if (!fullyPaid) {
                invoice.setPaidDate(null);
            }
        } else if (invoice.getStatus() == CustomerInvoiceStatus.PAID || invoice.getStatus() == CustomerInvoiceStatus.PARTIAL) {
            invoice.setStatus(CustomerInvoiceStatus.PENDING);
            invoice.setPaidDate(null);
        }
        invoiceRepository.save(invoice);

        auditTrail.log("invoice.updated", MODEL, invoice.getId(), AuditDetails.of(
                "invoice_number", invoice.getInvoiceNumber(),
                "old_total_amount", oldTotal,
                "total_amount", invoice.getTotalAmount(),
                "amount_due", invoice.getAmountDue(),
                "status", invoice.getStatus()));
        return toDetail(invoice);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CustomerInvoice invoice = find(id);
        if (invoiceQueries.hasPayments(id)) {
            throw new DataInUseException("This invoice has recorded payments and cannot be deleted");
        }
        auditTrail.log("invoice.deleted", MODEL, invoice.getId(), AuditDetails.of(
                "invoice_number", invoice.getInvoiceNumber(),
                "customer_id", invoice.getCustomer() != null ? invoice.getCustomer().getId() : null,
                "total_amount", invoice.getTotalAmount()));
        invoiceRepository.delete(invoice); // line items are removed with the invoice (cascade)
    }

    @Override
    @Transactional
    public InvoiceResponseDto recordPayment(Long id, InvoicePaymentRequestDto request) {
        CustomerInvoice invoice = find(id);
        if (invoice.getStatus() == CustomerInvoiceStatus.PAID) {
            throw new InvalidStateException("This invoice has already been paid in full");
        }
        if (invoice.getStatus() == CustomerInvoiceStatus.CANCELLED) {
            throw new InvalidStateException("A payment cannot be recorded on a cancelled invoice");
        }
        BigDecimal amount = MoneyUtil.round(request.getPaymentAmount());
        BigDecimal due = MoneyUtil.round(invoice.getAmountDue());
        if (amount.compareTo(due) > 0) {
            throw new BadRequestException("Payment amount cannot exceed the amount due (" + invoice.getCurrency()
                    + " " + due.toPlainString() + ")");
        }

        CustomerPayment payment = new CustomerPayment();
        payment.setCustomer(invoice.getCustomer());
        payment.setCustomerInvoice(invoice);
        payment.setPaymentNumber(nextPaymentNumber());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setAmount(amount);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setReferenceNumber(StringUtil.trimToNull(request.getReferenceNumber()));
        payment.setNotes(StringUtil.trimToNull(request.getNotes()));
        payment.setCurrency(invoice.getCurrency());
        payment.setExchangeRate(invoice.getExchangeRate());
        paymentRepository.save(payment);

        invoice.setAmountPaid(MoneyUtil.add(invoice.getAmountPaid(), amount));
        BigDecimal remaining = MoneyUtil.subtract(invoice.getTotalAmount(), invoice.getAmountPaid());
        if (remaining.signum() <= 0) {
            invoice.setStatus(CustomerInvoiceStatus.PAID);
            invoice.setPaidDate(request.getPaymentDate());
            invoice.setAmountDue(FinanceUtil.zero());
        } else {
            invoice.setStatus(CustomerInvoiceStatus.PARTIAL);
            invoice.setAmountDue(remaining);
        }
        invoiceRepository.save(invoice);

        auditTrail.log("invoice.payment_recorded", MODEL, invoice.getId(), AuditDetails.of(
                "invoice_number", invoice.getInvoiceNumber(),
                "payment_number", payment.getPaymentNumber(),
                "amount", amount,
                "payment_date", request.getPaymentDate(),
                "payment_method", request.getPaymentMethod(),
                "amount_due", invoice.getAmountDue(),
                "status", invoice.getStatus()));
        return toDetail(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceSummaryDto summary() {
        return InvoiceSummaryDto.builder()
                .totalInvoiced(MoneyUtil.round(invoiceQueries.sumTotalAmountExcluding(CustomerInvoiceStatus.CANCELLED)))
                .pendingAmount(MoneyUtil.round(invoiceQueries.sumAmountDueByStatus(CustomerInvoiceStatus.PENDING)))
                .overdueAmount(MoneyUtil.round(invoiceQueries.sumOverdueAmountDue(LocalDate.now(), OPEN_STATUSES)))
                .paidAmount(MoneyUtil.round(invoiceQueries.sumTotalAmountByStatus(CustomerInvoiceStatus.PAID)))
                .totalInvoices(invoiceRepository.count())
                .build();
    }

    // ---------------------------------------------------------------------------------------------

    private CustomerInvoice find(Long id) {
        return invoiceQueries.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
    }

    private InvoiceResponseDto toDetail(CustomerInvoice invoice) {
        return invoiceMapper.toDetailDto(invoice, invoice.getId() == null ? List.of() : invoiceQueries.findPayments(invoice.getId()));
    }

    /**
     * Request -> invoice header and lines. Each line total = quantity x unit price; subtotal = sum of the lines;
     * total = subtotal + tax - discount (PHP storeInvoice / updateInvoice).
     */
    private void apply(CustomerInvoice invoice, InvoiceRequestDto request) {
        invoice.setCustomer(resolver.customer(request.getCustomerId()));
        invoice.setTrip(resolver.trip(request.getTripId()));
        invoice.setOrder(resolver.order(request.getOrderId()));
        invoice.setInvoiceDate(request.getInvoiceDate());
        invoice.setDueDate(request.getDueDate());
        invoice.setPaymentTerms(StringUtil.trimToNull(request.getPaymentTerms()));
        invoice.setNotes(StringUtil.trimToNull(request.getNotes()));
        invoice.setCurrency(FinanceUtil.currencyOrDefault(request.getCurrency()));
        invoice.setExchangeRate(FinanceUtil.exchangeRateOrDefault(request.getExchangeRate()));

        // Replace the lines (orphan removal deletes the old rows)
        invoice.getLineItems().clear();
        BigDecimal subtotal = FinanceUtil.zero();
        for (InvoiceLineItemRequestDto line : request.getLineItems()) {
            InvoiceLineItem item = new InvoiceLineItem();
            item.setCustomerInvoice(invoice);
            item.setDescription(line.getDescription().trim());
            item.setQuantity(MoneyUtil.round(line.getQuantity()));
            item.setUnitPrice(MoneyUtil.round(line.getUnitPrice()));
            item.setTotalAmount(MoneyUtil.multiply(item.getQuantity(), item.getUnitPrice()));
            invoice.getLineItems().add(item);
            subtotal = MoneyUtil.add(subtotal, item.getTotalAmount());
        }

        BigDecimal tax = MoneyUtil.round(request.getTaxAmount());
        BigDecimal discount = MoneyUtil.round(request.getDiscountAmount());
        BigDecimal total = MoneyUtil.subtract(MoneyUtil.add(subtotal, tax), discount);
        if (total.signum() < 0) {
            throw new BadRequestException("The discount may not be larger than the subtotal plus tax");
        }
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(tax);
        invoice.setDiscountAmount(discount);
        invoice.setTotalAmount(total);
    }

    /** List query: customer, trip and order fetched with the page (not for the count query). */
    private static Specification<CustomerInvoice> fetchRelations() {
        return (root, query, cb) -> {
            Class<?> resultType = query.getResultType();
            if (resultType != Long.class && resultType != long.class) {
                root.fetch("customer", JoinType.LEFT);
                root.fetch("trip", JoinType.LEFT);
                root.fetch("order", JoinType.LEFT);
            }
            return null;
        };
    }

    /** Status filter; OVERDUE also matches pending/partial invoices past their due date. */
    private static Specification<CustomerInvoice> statusFilter(CustomerInvoiceStatus status) {
        if (status != CustomerInvoiceStatus.OVERDUE) {
            return SpecificationUtil.equal("status", status);
        }
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("status"), CustomerInvoiceStatus.OVERDUE),
                cb.and(root.get("status").in(OPEN_STATUSES),
                        cb.lessThan(root.<LocalDate>get("dueDate"), LocalDate.now())));
    }

    /** INV-2026120001 (CustomerInvoice::generateInvoiceNumber, sequence per month). */
    private String nextInvoiceNumber() {
        String prefix = FinanceConstants.INVOICE_PREFIX + LocalDate.now().format(DateUtil.YYYYMM);
        return ReferenceNumberUtil.next(prefix, invoiceQueries.findLastInvoiceNumber(prefix), FinanceConstants.INVOICE_PADDING);
    }

    /** PAY-202612-0001 (customer_payments.payment_number, sequence per month). */
    private String nextPaymentNumber() {
        String prefix = FinanceConstants.PAYMENT_PREFIX + LocalDate.now().format(DateUtil.YYYYMM) + "-";
        return ReferenceNumberUtil.next(prefix, invoiceQueries.findLastPaymentNumber(prefix), FinanceConstants.PAYMENT_PADDING);
    }
}
