package com.famari.accounting.serviceimpl.receivable;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.receivable.CustomerPaymentRequestDto;
import com.famari.accounting.dto.receivable.CustomerPaymentResponseDto;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.CustomerPayment;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod;
import com.famari.accounting.mapper.receivable.CustomerPaymentMapper;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.receivable.CustomerInvoiceRepository;
import com.famari.accounting.repository.receivable.CustomerPaymentRepository;
import com.famari.accounting.service.receivable.CustomerPaymentService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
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
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerPaymentServiceImpl implements CustomerPaymentService {

    private final CustomerPaymentRepository paymentRepository;
    private final CustomerInvoiceRepository invoiceRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CustomerPaymentMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerPaymentResponseDto> search(String search, Long customerId, Long invoiceId, CustomerPaymentPaymentMethod method,
                                                   LocalDate from, LocalDate to, Pageable pageable) {
        Specification<CustomerPayment> spec = Specification
                .where(SpecificationUtil.<CustomerPayment>search(search, "paymentNumber", "referenceNumber", "customer.name"))
                .and(SpecificationUtil.equal("customer.id", customerId))
                .and(SpecificationUtil.equal("customerInvoice.id", invoiceId))
                .and(SpecificationUtil.equal("paymentMethod", method))
                .and(SpecificationUtil.dateBetween("paymentDate", from, to));
        return paymentRepository.findAll(spec, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerPaymentResponseDto getById(Long id) {
        return mapper.toDto(paymentRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer payment", id)));
    }

    @Override
    @Transactional
    public CustomerPaymentResponseDto create(CustomerPaymentRequestDto request) {
        CustomerInvoice invoice = invoiceRepository.findByIdForUpdate(request.getCustomerInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer invoice", request.getCustomerInvoiceId()));
        if (invoice.getStatus() == CustomerInvoiceStatus.PAID || invoice.getStatus() == CustomerInvoiceStatus.CANCELLED) {
            throw new InvalidStateException("Invoice " + invoice.getInvoiceNumber() + " is "
                    + invoice.getStatus().name().toLowerCase() + " and cannot take payments.");
        }
        BigDecimal amount = MoneyUtil.round(request.getAmount());
        BigDecimal due = MoneyUtil.round(invoice.getAmountDue());
        if (amount.compareTo(due) > 0) {
            throw new BadRequestException("The payment (" + amount + ") is more than the amount due (" + due + ").");
        }
        BankAccount bankAccount = null;
        if (request.getBankAccountId() != null) {
            bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bank account", request.getBankAccountId()));
        }

        CustomerPayment payment = new CustomerPayment();
        payment.setCustomer(invoice.getCustomer());
        payment.setCustomerInvoice(invoice);
        payment.setPaymentNumber(nextNumber());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setAmount(amount);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setReferenceNumber(StringUtil.trimToNull(request.getReferenceNumber()));
        payment.setBankAccount(bankAccount);
        payment.setNotes(StringUtil.trimToNull(request.getNotes()));
        payment.setCurrency(invoice.getCurrency());
        payment.setExchangeRate(invoice.getExchangeRate());
        paymentRepository.save(payment);

        BigDecimal newDue = MoneyUtil.subtract(due, amount);
        invoice.setAmountPaid(MoneyUtil.add(invoice.getAmountPaid(), amount));
        invoice.setAmountDue(newDue);
        if (newDue.signum() <= 0) {
            invoice.setStatus(CustomerInvoiceStatus.PAID);
            invoice.setPaidDate(request.getPaymentDate());
        } else {
            invoice.setStatus(CustomerInvoiceStatus.PARTIAL);
        }

        auditTrail.log("customer_payment.created", "CustomerPayment", payment.getId(),
                Map.of("payment_number", payment.getPaymentNumber(), "invoice_number", invoice.getInvoiceNumber(), "amount", amount));
        return mapper.toDto(payment);
    }

    private String nextNumber() {
        String prefix = AccountingConstants.CUSTOMER_PAYMENT_PREFIX + DateUtil.today().getYear() + "-";
        String last = paymentRepository.findTopByPaymentNumberStartingWithOrderByPaymentNumberDesc(prefix)
                .map(CustomerPayment::getPaymentNumber).orElse(null);
        return ReferenceNumberUtil.next(prefix, last, AccountingConstants.NUMBER_PADDING);
    }
}
