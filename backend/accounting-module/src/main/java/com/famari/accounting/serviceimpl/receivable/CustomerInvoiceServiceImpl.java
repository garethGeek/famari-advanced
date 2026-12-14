package com.famari.accounting.serviceimpl.receivable;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.receivable.CustomerInvoiceRequestDto;
import com.famari.accounting.dto.receivable.CustomerInvoiceResponseDto;
import com.famari.accounting.dto.receivable.CustomerPaymentResponseDto;
import com.famari.accounting.dto.receivable.InvoiceLineRequestDto;
import com.famari.accounting.dto.receivable.ReceivableSummaryDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.InvoiceLineItem;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.accounting.mapper.receivable.CustomerInvoiceMapper;
import com.famari.accounting.mapper.receivable.CustomerPaymentMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.currency.CurrencyRepository;
import com.famari.accounting.repository.receivable.CustomerInvoiceRepository;
import com.famari.accounting.repository.receivable.CustomerPaymentRepository;
import com.famari.accounting.repository.receivable.ReceivableAgingView;
import com.famari.accounting.service.receivable.CustomerInvoiceService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.repository.customer.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerInvoiceServiceImpl implements CustomerInvoiceService {

    static final List<CustomerInvoiceStatus> CLOSED = List.of(CustomerInvoiceStatus.PAID, CustomerInvoiceStatus.CANCELLED);

    private final CustomerInvoiceRepository invoiceRepository;
    private final CustomerPaymentRepository paymentRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final CurrencyRepository currencyRepository;
    private final CustomerRepository customerRepository;
    private final CustomerInvoiceMapper mapper;
    private final CustomerPaymentMapper paymentMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerInvoiceResponseDto> search(String search, CustomerInvoiceStatus status, Long customerId,
                                                   boolean outstandingOnly, LocalDate from, LocalDate to, Pageable pageable) {
        Specification<CustomerInvoice> spec = Specification
                .where(SpecificationUtil.<CustomerInvoice>search(search, "invoiceNumber", "customer.name", "notes"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("customer.id", customerId))
                .and(SpecificationUtil.dateBetween("invoiceDate", from, to));
        if (outstandingOnly) {
            spec = spec.and((root, query, cb) -> root.get("status").in(CLOSED).not());
        }
        LocalDate today = DateUtil.today();
        return invoiceRepository.findAll(spec, pageable).map(i -> mapper.toListDto(i, today));
    }

    @Override
    @Transactional(readOnly = true)
    public ReceivableSummaryDto summary() {
        LocalDate today = DateUtil.today();
        ReceivableAgingView v = invoiceRepository.agingTotals(CLOSED, today.minusDays(30), today.minusDays(60), today.minusDays(90));
        BigDecimal days61To90 = MoneyUtil.round(v.getDays61To90());
        BigDecimal over90 = MoneyUtil.round(v.getOver90());
        return ReceivableSummaryDto.builder()
                .totalOutstanding(MoneyUtil.round(v.getTotalOutstanding()))
                .currentAmount(MoneyUtil.round(v.getCurrentAmount()))
                .days31To60(MoneyUtil.round(v.getDays31To60()))
                .days61To90(days61To90)
                .over90(over90)
                .over60(MoneyUtil.add(days61To90, over90))
                .invoiceCount(v.getInvoiceCount() == null ? 0 : v.getInvoiceCount())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerInvoiceResponseDto getById(Long id) {
        CustomerInvoice invoice = invoiceRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer invoice", id));
        List<CustomerPaymentResponseDto> payments = paymentRepository.findByCustomerInvoiceIdOrderByPaymentDateDescIdDesc(id)
                .stream().map(paymentMapper::toDto).toList();
        return mapper.toDto(invoice, payments, DateUtil.today());
    }

    @Override
    @Transactional
    public CustomerInvoiceResponseDto create(CustomerInvoiceRequestDto request) {
        if (!request.getDueDate().isAfter(request.getInvoiceDate())) {
            throw new BadRequestException("The due date must be after the invoice date.");
        }
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        CustomerInvoice invoice = new CustomerInvoice();
        invoice.setCustomer(customer);
        invoice.setInvoiceNumber(nextNumber());
        invoice.setInvoiceDate(request.getInvoiceDate());
        invoice.setDueDate(request.getDueDate());
        invoice.setPaymentTerms(StringUtil.trimToNull(request.getPaymentTerms()));
        invoice.setNotes(StringUtil.trimToNull(request.getNotes()));
        invoice.setCurrency(request.getCurrency() != null ? request.getCurrency().toUpperCase() : baseCurrency());
        invoice.setExchangeRate(request.getExchangeRate() != null ? request.getExchangeRate() : BigDecimal.ONE);
        if (request.getChartOfAccountId() != null) {
            invoice.setChartOfAccount(activeAccount(request.getChartOfAccountId()));
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (InvoiceLineRequestDto line : request.getLineItems()) {
            BigDecimal lineTotal = MoneyUtil.multiply(line.getQuantity(), line.getUnitPrice());
            InvoiceLineItem item = new InvoiceLineItem();
            item.setCustomerInvoice(invoice);
            item.setDescription(line.getDescription().trim());
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(MoneyUtil.round(line.getUnitPrice()));
            item.setTotalAmount(lineTotal);
            if (line.getChartOfAccountId() != null) {
                item.setChartOfAccount(activeAccount(line.getChartOfAccountId()));
            }
            invoice.getLineItems().add(item);
            subtotal = MoneyUtil.add(subtotal, lineTotal);
        }
        BigDecimal tax = MoneyUtil.round(MoneyUtil.zeroIfNull(request.getTaxAmount()));
        BigDecimal total = MoneyUtil.add(subtotal, tax);
        if (total.signum() <= 0) {
            throw new BadRequestException("The invoice total must be greater than zero.");
        }
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(tax);
        invoice.setDiscountAmount(MoneyUtil.round(BigDecimal.ZERO));
        invoice.setTotalAmount(total);
        invoice.setAmountPaid(MoneyUtil.round(BigDecimal.ZERO));
        invoice.setAmountDue(total);
        invoice.setStatus(CustomerInvoiceStatus.PENDING);
        invoiceRepository.save(invoice);

        auditTrail.log("customer_invoice.created", "CustomerInvoice", invoice.getId(),
                Map.of("invoice_number", invoice.getInvoiceNumber(), "total", total));
        return mapper.toDto(invoice, List.of(), DateUtil.today());
    }

    private ChartOfAccount activeAccount(Long id) {
        ChartOfAccount account = chartOfAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new BadRequestException("Account " + account.getAccountCode() + " is inactive.");
        }
        return account;
    }

    private String baseCurrency() {
        return currencyRepository.findFirstByIsBaseCurrencyTrue().map(c -> c.getCurrencyCode()).orElse("TZS");
    }

    private String nextNumber() {
        String prefix = AccountingConstants.INVOICE_PREFIX + DateUtil.today().getYear() + "-";
        String last = invoiceRepository.findTopByInvoiceNumberStartingWithOrderByInvoiceNumberDesc(prefix)
                .map(CustomerInvoice::getInvoiceNumber).orElse(null);
        return ReferenceNumberUtil.next(prefix, last, AccountingConstants.NUMBER_PADDING);
    }
}
